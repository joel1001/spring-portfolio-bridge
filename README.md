# Backend — Chat API

Spring Boot service for the portfolio AI chat. Deploy separately from the frontend.

**Render:** create a Web Service with **Root Directory** = `backend` (Docker).

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/health` | Health check |
| `POST` | `/api/v1/chat` | `{ "message": "..." }` → `{ "reply": "..." }` |

## Configuration

| Variable | Default | Purpose |
|----------|---------|---------|
| `PORT` | `8088` | HTTP port |
| `CORS_ALLOWED_ORIGINS` | `*` | Comma-separated frontend origins |
| `OPENAI_API_KEY` | — | Live OpenAI replies |
| `OPENAI_MODEL` | `gpt-4o-mini` | Model name |

## Run locally

```bash
cd backend
mvn spring-boot:run
```

Point the frontend at `http://localhost:8088` (`frontend/.env` → `VITE_CHAT_API_URL`).

See [docs/DESPLIEGUE.md](../docs/DESPLIEGUE.md) for full deploy steps.
