package com.devpilot.backend.service;

import com.devpilot.backend.dto.CodeChunk;
import com.devpilot.backend.dto.RepositoryFile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CodeChunkingService {

    private static final int CHUNK_SIZE = 50;
    private static final int OVERLAP = 10;

    public List<CodeChunk> chunkFile(RepositoryFile file) {

        List<CodeChunk> chunks = new ArrayList<>();

        String[] lines = file.content().split("\\R", -1);

        int start = 0;

        while (start < lines.length) {

            int end = Math.min(start + CHUNK_SIZE, lines.length);

            String content = String.join(
                    "\n",
                    java.util.Arrays.copyOfRange(lines, start, end)
            );

            chunks.add(new CodeChunk(
                    file.path(),
                    start + 1,
                    end,
                    content
            ));

            if (end == lines.length) {
                break;
            }

            start = end - OVERLAP;
        }

        return chunks;
    }


    public List<CodeChunk> chunkRepository(List<RepositoryFile> files) {

        List<CodeChunk> allChunks = new ArrayList<>();

        for (RepositoryFile file : files) {
            allChunks.addAll(chunkFile(file));
        }

        return allChunks;
    }
}