
package com.devpilot.backend.dto;

import java.util.List;

public record PullRequestAnalysisResponse(
        int pullNumber,
        String title,
        String analysis,
        List<SourceReference> sources
) {
    public record SourceReference(
            int id,
            String filePath,
            int startLine,
            int endLine
    ) {}
}
