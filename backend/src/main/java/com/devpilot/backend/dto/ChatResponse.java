
package com.devpilot.backend.dto;

import java.util.List;

public record ChatResponse(
        String answer,
        List<SourceReference> sources
) {
    public record SourceReference(
            int id,
            String filePath,
            int startLine,
            int endLine
    ) {
    }
}
