
package com.devpilot.backend.service;

import com.devpilot.backend.dto.RepositoryFile;
import com.devpilot.backend.entity.IndexedFile;
import com.devpilot.backend.repository.IndexedFileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class IncrementalIndexingService {

    private static final Logger log =
            LoggerFactory.getLogger(IncrementalIndexingService.class);

    private static final Set<String> EXCLUDED_FILES = Set.of(
            "uv.lock",
            "package-lock.json",
            "yarn.lock",
            "pnpm-lock.yaml",
            "poetry.lock",
            "cargo.lock",
            "gemfile.lock",
            "composer.lock"
    );

    private static final Set<String> EXCLUDED_DIRECTORIES = Set.of(
            "node_modules",
            "dist",
            "build",
            "target",
            ".venv",
            "venv",
            "__pycache__",
            ".git",
            ".next",
            "coverage",
            "out"
    );

    private static final Set<String> EXCLUDED_EXTENSIONS = Set.of(
            ".png", ".jpg", ".jpeg", ".gif", ".webp",
            ".ico", ".svg", ".pdf", ".zip", ".jar",
            ".class", ".pyc", ".pyo", ".exe", ".dll",
            ".so", ".bin", ".mp3", ".mp4", ".wav",
            ".woff", ".woff2", ".ttf", ".otf"
    );

    private final IndexedFileRepository indexedFileRepository;
    private final FileHashService fileHashService;
    private final CodeChunkingService codeChunkingService;
    private final VectorStoreService vectorStoreService;

    public IncrementalIndexingService(
            IndexedFileRepository indexedFileRepository,
            FileHashService fileHashService,
            CodeChunkingService codeChunkingService,
            VectorStoreService vectorStoreService
    ) {
        this.indexedFileRepository = indexedFileRepository;
        this.fileHashService = fileHashService;
        this.codeChunkingService = codeChunkingService;
        this.vectorStoreService = vectorStoreService;
    }

    public String indexRepository(
            List<RepositoryFile> currentFiles,
            String owner,
            String repo
    ) {
        log.info("Starting indexing for {}/{}", owner, repo);

        try {
            if (currentFiles == null) {
                currentFiles = List.of();
            }

            log.info("Total repository files received: {}", currentFiles.size());

            List<RepositoryFile> indexableFiles = currentFiles.stream()
                    .filter(this::isIndexable)
                    .toList();

            log.info("Files eligible for indexing: {}", indexableFiles.size());
            log.info("Files skipped: {}", currentFiles.size() - indexableFiles.size());

            List<RepositoryFile> changedFiles =
                    findChangedFiles(indexableFiles, owner, repo);

            log.info("Changed files found: {}", changedFiles.size());

            int processedCount = 0;

            for (RepositoryFile file : changedFiles) {

                log.info("Indexing file: {}", file.path());

                var chunks = codeChunkingService.chunkFile(file);

                log.info(
                        "Generated {} chunks for file: {}",
                        chunks.size(),
                        file.path()
                );

                vectorStoreService.replaceFileChunks(
                        chunks,
                        owner,
                        repo,
                        file.path()
                );

                log.info("Successfully stored vectors for: {}", file.path());

                updateFileHashes(List.of(file), owner, repo);

                processedCount++;

                log.info("Files processed: {}/{}",
                        processedCount, changedFiles.size());
            }

            Set<String> currentPaths = indexableFiles.stream()
                    .map(RepositoryFile::path)
                    .collect(Collectors.toSet());

            List<IndexedFile> previouslyIndexed =
                    indexedFileRepository.findByRepoOwnerAndRepoName(
                            owner,
                            repo
                    );

            int deletedCount = 0;

            for (IndexedFile indexedFile : previouslyIndexed) {

                if (!currentPaths.contains(indexedFile.getFilePath())) {

                    vectorStoreService.replaceFileChunks(
                            List.of(),
                            owner,
                            repo,
                            indexedFile.getFilePath()
                    );

                    indexedFileRepository
                            .deleteByRepoOwnerAndRepoNameAndFilePath(
                                    owner,
                                    repo,
                                    indexedFile.getFilePath()
                            );

                    deletedCount++;

                    log.info("Removed excluded or deleted file: {}",
                            indexedFile.getFilePath());
                }
            }

            log.info(
                    "Indexing completed for {}/{}. Changed: {}, Deleted: {}",
                    owner, repo, processedCount, deletedCount
            );

            return "Incremental indexing completed. Changed files: "
                    + processedCount
                    + ", Deleted files: "
                    + deletedCount;

        } catch (Exception e) {
            log.error(
                    "Indexing failed for repository {}/{}",
                    owner, repo, e
            );

            throw e;
        }
    }

    private boolean isIndexable(RepositoryFile file) {

        if (file == null || file.path() == null
                || file.content() == null
                || file.content().isBlank()) {
            return false;
        }

        String path = file.path().toLowerCase(Locale.ROOT);

        String fileName = path.substring(path.lastIndexOf('/') + 1);

        if (EXCLUDED_FILES.contains(fileName)) {
            return false;
        }

        String[] pathParts = path.split("/");

        for (String part : pathParts) {
            if (EXCLUDED_DIRECTORIES.contains(part)) {
                return false;
            }
        }

        for (String extension : EXCLUDED_EXTENSIONS) {
            if (fileName.endsWith(extension)) {
                return false;
            }
        }

        return true;
    }

    public List<RepositoryFile> findChangedFiles(
            List<RepositoryFile> currentFiles,
            String owner,
            String repo
    ) {
        return currentFiles.stream()
                .filter(file -> {

                    String newHash =
                            fileHashService.calculateHash(file.content());

                    return indexedFileRepository
                            .findByRepoOwnerAndRepoNameAndFilePath(
                                    owner,
                                    repo,
                                    file.path()
                            )
                            .map(existingFile ->
                                    !existingFile.getContentHash().equals(newHash)
                            )
                            .orElse(true);
                })
                .toList();
    }

    public void updateFileHashes(
            List<RepositoryFile> files,
            String owner,
            String repo
    ) {
        for (RepositoryFile file : files) {

            String hash =
                    fileHashService.calculateHash(file.content());

            IndexedFile indexedFile =
                    indexedFileRepository
                            .findByRepoOwnerAndRepoNameAndFilePath(
                                    owner,
                                    repo,
                                    file.path()
                            )
                            .orElseGet(IndexedFile::new);

            indexedFile.setRepoOwner(owner);
            indexedFile.setRepoName(repo);
            indexedFile.setFilePath(file.path());
            indexedFile.setContentHash(hash);
            indexedFile.setIndexedAt(LocalDateTime.now());

            indexedFileRepository.save(indexedFile);
        }
    }
}
