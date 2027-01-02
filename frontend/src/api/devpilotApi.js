
import api from "./client";

const API_BASE_URL = "https://devpilot-backend-b22u.onrender.com";

// GitHub OAuth Login
export const loginWithGitHub = () => {
    window.location.assign(
        `${API_BASE_URL}/oauth2/authorization/github`
    );
};

// GitHub User
export const getCurrentUser = () => api.get("/api/github/me");

// Repositories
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

// RAG Chat
export const chatWithCodebase = (question, owner, repo) =>
    api.post("/api/chat", { question, owner, repo });

// Code Search
export const searchCode = (query, owner, repo) =>
    api.get("/api/search", { params: { query, owner, repo } });

// Pull Requests
export const getPullRequests = (owner, repo, state = "open", page = 1, perPage = 30) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls`, {
        params: { state, page, perPage },
    });

export const getPullRequestDetails = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}`);

export const getPullRequestFiles = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/files`);

export const getPullRequestDiff = (owner, repo, pullNumber) =>
    api.get(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/diff`);

// AI Pull Request Analysis
export const analyzePullRequest = (owner, repo, pullNumber) =>
    api.post(`/api/github/repos/${encodeURIComponent(owner)}/${encodeURIComponent(repo)}/pulls/${pullNumber}/analyze`);
