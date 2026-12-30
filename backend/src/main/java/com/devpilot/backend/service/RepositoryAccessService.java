
package com.devpilot.backend.service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

@Service
public class RepositoryAccessService {

    private final GitHubService gitHubService;

    public RepositoryAccessService(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    public void verifyAccess(
            String accessToken,
            String owner,
            String repo
    ) {

        JsonNode repository = gitHubService.getRepoDetails(
                accessToken,
                owner,
                repo
        );

        if (repository == null || repository.isEmpty()) {
            throw new IllegalArgumentException(
                    "Repository not found or access denied."
            );
        }

        String actualOwner = repository
                .path("owner")
                .path("login")
                .asText();

        if (!actualOwner.equalsIgnoreCase(owner)
                || !repository.path("name").asText()
                .equalsIgnoreCase(repo)) {

            throw new IllegalArgumentException(
                    "Repository access could not be verified."
            );
        }
    }
}
