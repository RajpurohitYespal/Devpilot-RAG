package com.devpilot.backend.controller;

import com.devpilot.backend.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    @GetMapping("/api/embeddings")
    public float[] generateEmbedding(@RequestParam String text) {
        return embeddingService.generateEmbedding(text);
    }
}