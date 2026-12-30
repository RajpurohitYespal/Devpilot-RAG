
package com.devpilot.backend.service;

import com.devpilot.backend.dto.RepositoryFile;
import com.devpilot.backend.entity.IndexedFile;
import com.devpilot.backend.repository.IndexedFileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class IncrementalIndexingService {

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

        // 1. Identify new and modified files
        List<RepositoryFile> changedFiles =
                findChangedFiles(currentFiles, owner, repo);

        // 2. Chunk and index changed files
        for (RepositoryFile file : changedFiles) {

            var chunks = codeChunkingService.chunkFile(file);

            vectorStoreService.replaceFileChunks(
                    chunks,
                    owner,
                    repo,
                    file.path()
            );

            // Save hash after successful indexing
            updateFileHashes(List.of(file), owner, repo);
        }

        // 3. Identify deleted files
        Set<String> currentPaths = currentFiles.stream()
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

                // Remove old vectors for this file
                vectorStoreService.replaceFileChunks(
                        List.of(),
                        owner,
                        repo,
                        indexedFile.getFilePath()
                );

                // Remove file tracking record
                indexedFileRepository
                        .deleteByRepoOwnerAndRepoNameAndFilePath(
                                owner,
                                repo,
                                indexedFile.getFilePath()
                        );

                deletedCount++;
            }
        }

        return "Incremental indexing completed. Changed files: "
                + changedFiles.size()
                + ", Deleted files: "
                + deletedCount;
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
