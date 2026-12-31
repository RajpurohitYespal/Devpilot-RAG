import api from "./client";

export const loginWithGitHub = () => {
  window.location.assign("http://localhost:8080/oauth2/authorization/github");
};
export const getCurrentUser = () => api.get("/api/github/me");

export const getRepositories = () => api.get("/api/github/repos");

export const getRepositoryDetails = (owner, repo) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}`);

export const getRepositoryFiles = (owner, repo) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/files`);

export const getRepositoryChunks = (owner, repo) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/chunks`);

export const getChunkCount = (owner, repo) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/chunks/count`);

export const indexRepository = (owner, repo) =>
    api.post(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/index`);

export const chatWithCodebase = (question, owner, repo) =>
    api.post("/api/chat", { question, owner, repo });

export const searchCode = (query, owner, repo) =>
    api.get("/api/search", { params: { query, owner, repo } });

export const getPullRequests = (owner, repo, state = "open", page = 1, perPage = 30) =>
    api.get(
        `/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls`,
        { params: { state, page, perPage } }
    );

export const getPullRequestDetails = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}`);

export const getPullRequestFiles = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/files`);

export const getPullRequestDiff = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/diff`);

export const analyzePullRequest = (owner, repo, pullNumber) =>
    api.post(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/analyze`);