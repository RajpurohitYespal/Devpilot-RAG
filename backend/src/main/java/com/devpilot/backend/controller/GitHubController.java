package com.devpilot.backend.controller;


import com.devpilot.backend.github.GitHubService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;

import java.util.List;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GitHubController {


    private final GitHubService gitHubService;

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

        return gitHubService.getContents(accessToken, owner, repo,path);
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
}
