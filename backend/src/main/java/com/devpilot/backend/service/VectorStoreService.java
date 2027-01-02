
package com.devpilot.backend.service;

import com.devpilot.backend.dto.CodeChunk;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    private List<Document> convertToDocuments(
            List<CodeChunk> chunks,
            String owner,
            String repo
    ) {
        return chunks.stream()
                .filter(chunk -> chunk != null
                        && chunk.content() != null
                        && !chunk.content().isBlank()
                        && chunk.filePath() != null)
                .map(chunk -> new Document(
                        chunk.content().trim(),
                        Map.of(
                                "filePath", chunk.filePath(),
                                "startLine", chunk.startLine(),
                                "endLine", chunk.endLine(),
                                "repoOwner", owner,
                                "repoName", repo
                        )
                ))
                .toList();
    }

    // Delete old chunks and store the latest repository chunks
    public void replaceRepositoryChunks(
            List<CodeChunk> chunks,
            String owner,
            String repo
    ) {
        if (chunks == null || chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot index an empty repository."
            );
        }

        List<Document> documents =
                convertToDocuments(chunks, owner, repo);

        if (documents.isEmpty()) {
            throw new IllegalArgumentException(
                    "No valid code content found to generate embeddings."
            );
        }

        String filter = "repoOwner == '" + owner
                + "' && repoName == '" + repo + "'";

        vectorStore.delete(filter);

        vectorStore.add(documents);
    }

    // Semantic search
    public List<Document> searchSimilarChunks(
            String query,
            String owner,
            String repo
    ) {
        String filterExpression =
                "repoOwner == '" + owner
                        + "' && repoName == '" + repo + "'";

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.70)
                .filterExpression(filterExpression)
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }

    // Replace chunks belonging to one file
    public void replaceFileChunks(
            List<CodeChunk> chunks,
            String owner,
            String repo,
            String filePath
    ) {
        FilterExpressionBuilder builder =
                new FilterExpressionBuilder();

        var filter = builder.and(
                builder.and(
                        builder.eq("repoOwner", owner),
                        builder.eq("repoName", repo)
                ),
                builder.eq("filePath", filePath)
        ).build();

        List<Document> documents = chunks == null
                ? List.of()
                : convertToDocuments(chunks, owner, repo);

        vectorStore.delete(filter);

        if (documents.isEmpty()) {
            return;
        }

        vectorStore.add(documents);
    }
}
