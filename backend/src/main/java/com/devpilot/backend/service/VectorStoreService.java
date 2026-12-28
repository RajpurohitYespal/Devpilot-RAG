package com.devpilot.backend.service;

import com.devpilot.backend.dto.CodeChunk;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final VectorStore vectorStore;



    public void storeChunks(List<CodeChunk> chunks) {

        List<Document> documents = chunks.stream()
                .map(chunk -> new Document(
                        chunk.content(),
                        Map.of(
                                "filePath", chunk.filePath(),
                                "startLine", chunk.startLine(),
                                "endLine", chunk.endLine()
                        )
                ))
                .toList();

        vectorStore.add(documents);
    }
}