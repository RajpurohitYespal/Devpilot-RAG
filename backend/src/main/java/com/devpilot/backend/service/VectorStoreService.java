
package com.devpilot.backend.service;
import com.devpilot.backend.dto.CodeChunk;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import java.util.List;
import java.util.Map;

@Service
public class VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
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

        // 1. Delete previously indexed chunks for this repository
        String filter = "repoOwner == '" + owner
                + "' && repoName == '" + repo + "'";

        vectorStore.delete(filter);

        // 2. Convert CodeChunks into Documents
        List<Document> documents = chunks.stream()
                .map(chunk -> new Document(
                        chunk.content(),
                        Map.of(
                                "filePath", chunk.filePath(),
                                "startLine", chunk.startLine(),
                                "endLine", chunk.endLine(),
                                "repoOwner", owner,
                                "repoName", repo
                        )
                ))
                .toList();

        // 3. Generate embeddings and store documents in PGVector
        vectorStore.add(documents);
    }

    // Semantic search


    public List<Document> searchSimilarChunks(
            String query,
            String owner,
            String repo
    ) {
        String filterExpression =
                "repoOwner == '" + owner +
                        "' && repoName == '" + repo + "'";

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.70)
                .filterExpression(filterExpression)
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }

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

        // Remove previous chunks for this file
        vectorStore.delete(filter);

        // If the updated file has no chunks, stop here
        if (chunks == null || chunks.isEmpty()) {
            return;
        }

        // Convert updated chunks into Documents
        List<Document> documents = chunks.stream()
                .map(chunk -> new Document(
                        chunk.content(),
                        Map.of(
                                "filePath", chunk.filePath(),
                                "startLine", chunk.startLine(),
                                "endLine", chunk.endLine(),
                                "repoOwner", owner,
                                "repoName", repo
                        )
                ))
                .toList();

        // Generate embeddings and store new documents
        vectorStore.add(documents);
    }

}
