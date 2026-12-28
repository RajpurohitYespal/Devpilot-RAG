package com.devpilot.backend.dto;

public record RepositoryFile(
        String path,
        String content
) {
}