# DevPilot Frontend

React + Vite frontend for the DevPilot Spring Boot backend.

## Features

- GitHub OAuth login through Spring Security
- GitHub repository dashboard and repository selection
- Repository indexing through the incremental indexing endpoint
- Codebase chat with source file and line citations
- Pull request listing and Gemini-powered PR analysis
- Responsive dark developer dashboard

## Requirements

- Node.js 18+
- npm
- DevPilot Spring Boot backend running at `http://localhost:8080`
- GitHub OAuth configuration already set up in the backend

## Run locally

From this directory:

```bash
npm install
npm run dev
```

Open `http://localhost:5173`.

The Vite development server proxies `/api`, `/oauth2`, `/login`, `/logout`, and `/error` to the backend on port 8080.

## Backend assumptions

The frontend expects the backend endpoints currently implemented in DevPilot:

- `GET /api/github/me`
- `GET /api/github/repos`
- `GET /api/github/repos/{owner}/{repo}/chunks/count`
- `POST /api/github/repos/{owner}/{repo}/index`
- `POST /api/chat`
- `GET /api/github/repos/{owner}/{repo}/pulls`
- `POST /api/github/repos/{owner}/{repo}/pulls/{pullNumber}/analyze`

Chat response shape:

```json
{
  "answer": "Answer text",
  "sources": [
    {
      "id": 1,
      "filePath": "src/example.java",
      "startLine": 1,
      "endLine": 20
    }
  ]
}
```

PR analysis response shape:

```json
{
  "pullNumber": 12,
  "title": "Example PR",
  "analysis": "Review text",
  "sources": []
}
```

## Important integration notes

- OAuth starts at `/oauth2/authorization/github`.
- Axios sends credentials with requests.
- This setup uses the Vite proxy for local development; it is not a production reverse proxy.
- The backend's current security configuration disables CSRF. Revisit CSRF protection and session/cookie settings before production deployment.
- The UI does not implement a logout action because a dedicated backend logout flow has not yet been confirmed.
- AI review output is advisory and should be checked against the actual source code.
