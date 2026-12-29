package com.devpilot.backend.controller;


import com.devpilot.backend.dto.CodeChunk;
import com.devpilot.backend.dto.RepositoryFile;
import com.devpilot.backend.service.CodeChunkingService;
import com.devpilot.backend.service.GitHubService;
import com.devpilot.backend.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;

import java.util.List;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GitHubController {


    private final GitHubService gitHubService;
    private final VectorStoreService vectorStoreService;

    @GetMapping("/me")
    public JsonNode getAuthenticatedUser(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getAuthenticatedUser(accessToken);
    }

    @GetMapping("/repos")
    public List<JsonNode> getAllRepos(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getAllRepos(accessToken);
    }

    @GetMapping("/repos/{owner}/{repo}")
    public JsonNode getRepoDetails(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getRepoDetails(accessToken, owner, repo);
    }

    @GetMapping("/repos/{owner}/{repo}/branches")
    public JsonNode getBranches(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getBranches(accessToken, owner, repo);
    }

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

        return gitHubService.getContents(accessToken, owner, repo, path);
    }

    @GetMapping("/repos/{owner}/{repo}/contents")
    public JsonNode getRootContents(
            @PathVariable String owner,
            @PathVariable String repo,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getContents(accessToken, owner, repo, "");
    }


    @GetMapping("/repos/{owner}/{repo}/files")
    public List<RepositoryFile> getRepositoryFiles(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo
    ) {
        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return gitHubService.getRepositoryFiles(
                accessToken, owner, repo
        );
    }

    private final CodeChunkingService codeChunkingService;

    @GetMapping("/repos/{owner}/{repo}/chunks")
    public List<CodeChunk> getRepositoryChunks(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo
    ) {
        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(accessToken, owner, repo);

        return codeChunkingService.chunkRepository(files);
    }

    @GetMapping("/repos/{owner}/{repo}/chunks/count")
    public int getChunkCount(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo
    ) {
        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(accessToken, owner, repo);

        return codeChunkingService.chunkRepository(files).size();
    }


    @PostMapping("/repos/{owner}/{repo}/index")
    public String indexRepository(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @PathVariable String owner,
            @PathVariable String repo
    ) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        // 1. Fetch repository files
        List<RepositoryFile> files =
                gitHubService.getRepositoryFiles(
                        accessToken, owner, repo
                );

        // 2. Split files into code chunks
        List<CodeChunk> chunks =
                codeChunkingService.chunkRepository(files);

        // 3. Replace previously indexed repository chunks
        vectorStoreService.replaceRepositoryChunks(
                chunks, owner, repo
        );

        return "Repository indexed successfully. Total chunks: "
                + chunks.size();
    }

}