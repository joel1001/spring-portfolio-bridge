# spring-portfolio-bridge

Chat API (Spring Boot) for the portfolio frontend.

## Run locally

```bash
cd backend/spring-portfolio-bridge
mvn spring-boot:run
```

Loads `OPENAI_API_KEY` from `backend/.env` (parent folder) or from `.env` in this folder.

Default URL: http://localhost:8088

## Deploy on Render

| Setting | Value |
|---------|--------|
| Root Directory | `backend/spring-portfolio-bridge` |
| Runtime | Docker |

Environment: `OPENAI_API_KEY`, `CORS_ALLOWED_ORIGINS`, optional `OPENAI_MODEL`.
