
package com.devpilot.backend.controller;

import com.devpilot.backend.dto.PullRequestAnalysisResponse;
import com.devpilot.backend.service.GitHubService;
import com.devpilot.backend.service.PullRequestAnalysisService;
import com.devpilot.backend.service.RepositoryAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/github/repos/{owner}/{repo}/pulls")
@RequiredArgsConstructor
public class PullRequestController {

    private final GitHubService gitHubService;
    private final PullRequestAnalysisService pullRequestAnalysisService;
    private final RepositoryAccessService repositoryAccessService;

    // List pull requests
    @GetMapping
    public JsonNode getPullRequests(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "open") String state,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int perPage) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getPullRequests(
                accessToken, owner, repo, state, page, perPage
        );
    }

    // Pull request details
    @GetMapping("/{pullNumber}")
    public JsonNode getPullRequestDetails(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getPullRequestDetails(
                accessToken, owner, repo, pullNumber
        );
    }

    // Changed files
    @GetMapping("/{pullNumber}/files")
    public JsonNode getPullRequestFiles(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getPullRequestFiles(
                accessToken, owner, repo, pullNumber
        );
    }

    // Complete PR diff
    @GetMapping("/{pullNumber}/diff")
    public String getPullRequestDiff(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getPullRequestDiff(
                accessToken, owner, repo, pullNumber
        );
    }

    // AI-powered PR analysis
    @PostMapping("/{pullNumber}/analyze")
    public PullRequestAnalysisResponse analyzePullRequest(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return pullRequestAnalysisService.analyzePullRequest(
                accessToken, owner, repo, pullNumber
        );
    }
}
