package com.devpilot.backend.dto;

public record CodeChunk(
        String filePath,
        int startLine,
        int endLine,
        String content
) {
}