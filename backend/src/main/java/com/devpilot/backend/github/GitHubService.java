package com.devpilot.backend.github;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubService {

    private final RestClient restClient;

    public GitHubService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    public JsonNode getAuthenticatedUser(String accessToken) {
        return restClient.get()
                .uri("/user")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }


    public JsonNode getRepos(String accessToken, int page, int perPage) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/user/repos")
                        .queryParam("per_page", perPage)
                        .queryParam("page", page)
                        .build())
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getRepoDetails(String accessToken, String owner, String repo) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getBranches(String accessToken, String owner, String repo)
    {
        return restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getContents(String accessToken, String owner, String repo, String path) {

        String endpoint = path == null || path.isBlank()
                ? "/repos/{owner}/{repo}/contents"
                : "/repos/{owner}/{repo}/contents/{path}";

        if (path == null || path.isBlank()) {
            return restClient.get()
                    .uri(endpoint, owner, repo)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(JsonNode.class);
        }

        return restClient.get()
                .uri(endpoint, owner, repo, path)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    public List<JsonNode> getAllRepos(String accessToken) {

        List<JsonNode> repositories = new ArrayList<>();

        int page = 1;
        int perPage = 100;

        while (true) {

            JsonNode pageData = getRepos(accessToken, page, perPage);

            if (pageData == null || pageData.isEmpty()) {
                break;
            }

            pageData.forEach(repositories::add);

            page++;
        }

        return repositories;
    }


}