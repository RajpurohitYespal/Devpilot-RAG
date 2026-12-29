package com.devpilot.backend.controller;

import com.devpilot.backend.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final VectorStoreService vectorStoreService;



    @GetMapping
    public List<Document> search(@RequestParam String query) {
        return vectorStoreService.searchSimilarChunks(query);
    }
}