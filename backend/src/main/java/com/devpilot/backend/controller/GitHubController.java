
package com.devpilot.backend.controller;

import com.devpilot.backend.dto.CodeChunk;
import com.devpilot.backend.dto.RepositoryFile;
import com.devpilot.backend.service.CodeChunkingService;
import com.devpilot.backend.service.GitHubService;
import com.devpilot.backend.service.IncrementalIndexingService;
import com.devpilot.backend.service.RepositoryAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GitHubController {

    private final GitHubService gitHubService;
    private final IncrementalIndexingService incrementalIndexingService;
    private final CodeChunkingService codeChunkingService;
    private final RepositoryAccessService repositoryAccessService;

    // Authenticated user
    @GetMapping("/me")
    public JsonNode getAuthenticatedUser(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getAuthenticatedUser(accessToken);
    }

    // All repositories
    @GetMapping("/repos")
    public List<JsonNode> getAllRepos(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getAllRepos(accessToken);
    }

    // Repository details
    @GetMapping("/repos/{owner}/{repo}")
    public JsonNode getRepoDetails(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getRepoDetails(
                accessToken, owner, repo
        );
    }

    // Repository branches
    @GetMapping("/repos/{owner}/{repo}/branches")
    public JsonNode getBranches(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getBranches(
                accessToken, owner, repo
        );
    }

    // Repository contents
    @GetMapping("/repos/{owner}/{repo}/contents/{path}")
    public JsonNode getContents(
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable String path,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getContents(
                accessToken, owner, repo, path
        );
    }

    // Repository root contents
    @GetMapping("/repos/{owner}/{repo}/contents")
    public JsonNode getRootContents(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getContents(
                accessToken, owner, repo, ""
        );
    }

    // Repository files
    @GetMapping("/repos/{owner}/{repo}/files")
    public List<RepositoryFile> getRepositoryFiles(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        return gitHubService.getRepositoryFiles(
                accessToken, owner, repo
        );
    }

    // Repository chunks
    @GetMapping("/repos/{owner}/{repo}/chunks")
    public List<CodeChunk> getRepositoryChunks(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(
                        accessToken, owner, repo
                );

        return codeChunkingService.chunkRepository(files);
    }

    // Chunk count
    @GetMapping("/repos/{owner}/{repo}/chunks/count")
    public int getChunkCount(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(
                        accessToken, owner, repo
                );

        return codeChunkingService.chunkRepository(files).size();
    }

    // Incremental repository indexing
    @PostMapping("/repos/{owner}/{repo}/index")
    public String indexRepository(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        repositoryAccessService.verifyAccess(
                accessToken, owner, repo
        );

        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(
                        accessToken, owner, repo
                );

        return incrementalIndexingService.indexRepository(
                files,
                owner,
                repo
        );
    }
}
