
package com.devpilot.backend.controller;

import com.devpilot.backend.service.GitHubService;
import com.devpilot.backend.service.RepositoryAccessService;
import com.devpilot.backend.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final VectorStoreService vectorStoreService;
    private final RepositoryAccessService repositoryAccessService;

    @GetMapping
    public List<Document> search(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @RequestParam String query,
            @RequestParam String owner,
            @RequestParam String repo
    ) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        // Verify repository access
        repositoryAccessService.verifyAccess(
                accessToken,
                owner,
                repo
        );

        // Perform semantic search
        return vectorStoreService.searchSimilarChunks(
                query,
                owner,
                repo
        );
    }
}
