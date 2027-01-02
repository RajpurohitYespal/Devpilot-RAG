
package com.devpilot.backend.service;

import com.devpilot.backend.dto.CodeChunk;
import com.devpilot.backend.dto.RepositoryFile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CodeChunkingService {

    private static final int MAX_CHUNK_CHARS = 4000;

    public List<CodeChunk> chunkFile(RepositoryFile file) {

        List<CodeChunk> chunks = new ArrayList<>();

        if (file == null || file.content() == null
                || file.content().isBlank()) {
            return chunks;
        }

        String cleanContent = file.content().replace("\u0000", "");

        if (cleanContent.isBlank()) {
            return chunks;
        }

        String[] lines = cleanContent.split("\\R", -1);

        StringBuilder currentChunk = new StringBuilder();
        int chunkStartLine = 1;
        int currentLine = 1;

        for (String line : lines) {

            // Split exceptionally long lines into smaller pieces.
            if (line.length() > MAX_CHUNK_CHARS) {

                if (!currentChunk.isEmpty()) {
                    chunks.add(new CodeChunk(
                            file.path(),
                            chunkStartLine,
                            currentLine - 1,
                            currentChunk.toString()
                    ));

                    currentChunk.setLength(0);
                }

                for (int i = 0; i < line.length(); i += MAX_CHUNK_CHARS) {

                    int end = Math.min(
                            i + MAX_CHUNK_CHARS,
                            line.length()
                    );

                    chunks.add(new CodeChunk(
                            file.path(),
                            currentLine,
                            currentLine,
                            line.substring(i, end)
                    ));
                }

                currentLine++;
                chunkStartLine = currentLine;
                continue;
            }

            int additionalLength = line.length()
                    + (currentChunk.isEmpty() ? 0 : 1);

            if (currentChunk.length() + additionalLength
                    > MAX_CHUNK_CHARS) {

                chunks.add(new CodeChunk(
                        file.path(),
                        chunkStartLine,
                        currentLine - 1,
                        currentChunk.toString()
                ));

                currentChunk.setLength(0);
                chunkStartLine = currentLine;
            }

            if (!currentChunk.isEmpty()) {
                currentChunk.append("\n");
            }

            currentChunk.append(line);
            currentLine++;
        }

        if (!currentChunk.isEmpty()) {
            chunks.add(new CodeChunk(
                    file.path(),
                    chunkStartLine,
                    currentLine - 1,
                    currentChunk.toString()
            ));
        }

        return chunks;
    }

    public List<CodeChunk> chunkRepository(List<RepositoryFile> files) {

        List<CodeChunk> allChunks = new ArrayList<>();

        if (files == null) {
            return allChunks;
        }

        for (RepositoryFile file : files) {
            allChunks.addAll(chunkFile(file));
        }

        return allChunks;
    }
}
