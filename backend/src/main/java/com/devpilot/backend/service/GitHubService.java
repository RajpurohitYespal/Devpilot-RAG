
package com.devpilot.backend.service;

import com.devpilot.backend.dto.RepositoryFile;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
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

    // AUTHENTICATED USER

    public JsonNode getAuthenticatedUser(String accessToken) {
        return restClient.get()
                .uri("/user")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    // REPOSITORIES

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

    public List<JsonNode> getAllRepos(String accessToken) {
        List<JsonNode> repositories = new ArrayList<>();
        int page = 1;

        while (true) {
            JsonNode pageData = getRepos(accessToken, page, 100);

            if (pageData == null || pageData.isEmpty()) {
                break;
            }

            pageData.forEach(repositories::add);
            page++;
        }

        return repositories;
    }

    public JsonNode getRepoDetails(
            String accessToken, String owner, String repo) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getBranches(
            String accessToken, String owner, String repo) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    // REPOSITORY CONTENTS

    public JsonNode getContents(
            String accessToken,
            String owner,
            String repo,
            String path) {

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

    public List<String> getAllFiles(
            String accessToken,
            String owner,
            String repo,
            String path) {

        List<String> files = new ArrayList<>();

        JsonNode contents = getContents(accessToken, owner, repo, path);

        if (contents == null || !contents.isArray()) {
            return files;
        }

        for (JsonNode node : contents) {
            String type = node.get("type").asText();
            String filePath = node.get("path").asText();

            if (shouldIgnoreFile(filePath)) {
                continue;
            }

            if (type.equals("dir")) {
                files.addAll(
                        getAllFiles(accessToken, owner, repo, filePath)
                );
            } else if (type.equals("file")) {
                files.add(filePath);
            }
        }

        return files;
    }

    private boolean shouldIgnoreFile(String path) {

        String lowerPath = path.toLowerCase();

        String[] ignoredDirectories = {
                "node_modules", "target", "dist", "build",
                ".git", ".idea", "__pycache__", "vendor"
        };

        String[] ignoredFiles = {
                "package-lock.json", "yarn.lock", "pnpm-lock.yaml",
                "pom.xml", "gradle.lockfile"
        };

        String[] ignoredExtensions = {
                ".class", ".jar", ".war", ".exe", ".dll",
                ".png", ".jpg", ".jpeg", ".gif", ".svg",
                ".mp4", ".mp3", ".pdf", ".zip"
        };

        for (String directory : ignoredDirectories) {
            if (lowerPath.contains(directory + "/")
                    || lowerPath.equals(directory)) {
                return true;
            }
        }

        String fileName =
                lowerPath.substring(lowerPath.lastIndexOf("/") + 1);

        for (String file : ignoredFiles) {
            if (fileName.equals(file)) {
                return true;
            }
        }

        for (String extension : ignoredExtensions) {
            if (lowerPath.endsWith(extension)) {
                return true;
            }
        }

        return false;
    }

    public String getFileContent(
            String accessToken,
            String owner,
            String repo,
            String path) {

        JsonNode response = getContents(
                accessToken, owner, repo, path
        );

        String encodedContent = response.get("content").asText();

        byte[] decodedBytes = Base64.getMimeDecoder()
                .decode(encodedContent);

        return new String(decodedBytes, StandardCharsets.UTF_8);
    }

    public List<RepositoryFile> getRepositoryFiles(
            String accessToken,
            String owner,
            String repo) {

        List<RepositoryFile> repositoryFiles = new ArrayList<>();

        List<String> filePaths = getAllFiles(
                accessToken, owner, repo, ""
        );

        for (String path : filePaths) {

            if (shouldIgnoreFile(path)) {
                continue;
            }

            String content = getFileContent(
                    accessToken, owner, repo, path
            );

            repositoryFiles.add(
                    new RepositoryFile(path, content)
            );
        }

        return repositoryFiles;
    }

    // PULL REQUESTS

    // Fetch repository pull requests
    public JsonNode getPullRequests(
            String accessToken,
            String owner,
            String repo,
            String state,
            int page,
            int perPage) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/pulls")
                        .queryParam("state", state)
                        .queryParam("page", page)
                        .queryParam("per_page", perPage)
                        .build(owner, repo))
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    // Fetch details of one pull request
    public JsonNode getPullRequestDetails(
            String accessToken,
            String owner,
            String repo,
            int pullNumber) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls/{pullNumber}",
                        owner, repo, pullNumber)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    // Fetch files changed in a pull request
    public JsonNode getPullRequestFiles(
            String accessToken,
            String owner,
            String repo,
            int pullNumber) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/pulls/{pullNumber}/files")
                        .queryParam("per_page", 100)
                        .build(owner, repo, pullNumber))
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);
    }

    // Fetch complete PR diff as text
    public String getPullRequestDiff(
            String accessToken,
            String owner,
            String repo,
            int pullNumber) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls/{pullNumber}",
                        owner, repo, pullNumber)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/vnd.github.diff")
                .retrieve()
                .body(String.class);
    }
}
