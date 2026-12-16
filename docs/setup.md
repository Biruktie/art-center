# ArtCenter Local Setup & Verification Guide

## 1. Environment Configuration

Copy the example environment files before starting any service:
```bash
cp .env.example .env
cp frontend/.env.example frontend/.env.local
cp backend/.env.example backend/.env
cp discovery/.env.example discovery/.env
```

## 2. Running Locally (Recommended Hybrid Mode)

1. Start **PostgreSQL 17**, **Mailpit**, and **Python Discovery** in Docker:
   ```bash
   docker compose up -d postgres mailpit discovery
   ```
2. Run **Spring Boot** directly for fast hot-reload & debugging:
   ```bash
   cd backend
   ./mvnw spring-boot:run          # Windows PowerShell: .\mvnw.cmd spring-boot:run
   ```
   - Flyway runs `V1__init.sql` automatically on startup.
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - Health check: `http://localhost:8080/api/v1/health`
3. Run **Next.js** directly:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   - Frontend: `http://localhost:3000`
   - Mailpit email inbox: `http://localhost:8025`

## 3. Running Tests & Quality Checks

- **Frontend:** `cd frontend && npm run lint && npm run typecheck && npm run build`
- **Backend:** `cd backend && ./mvnw test`
- **Discovery:** `cd discovery && pip install -e ".[dev]" && ruff check app tests && pytest`

## 4. Switching External Providers for Demo

- **Media Storage:** Set `MEDIA_STORAGE_PROVIDER=cloudinary` and supply `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`.
- **Email (Brevo SMTP):** Set `MAIL_HOST=smtp-relay.brevo.com`, `MAIL_PORT=587`, `MAIL_USERNAME`, `MAIL_PASSWORD`.
- **SMS OTP (AfroMessage):** Set `SMS_PROVIDER=afromessage` and supply `AFROMESSAGE_API_KEY` (leave `console` locally to print OTP codes to backend logs).

## 5. Pushing to GitHub

```bash
git remote add origin https://github.com/<your-org-or-user>/artcenter.git
git branch -M main
git push -u origin main
```
