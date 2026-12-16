# ArtCenter

**Digital Art Marketplace & Exhibition Platform** connecting visual artists, collectors, curators, and institutions.

## Architecture Overview

ArtCenter uses a **Modular Monolithic Architecture** complemented by a separate **Python Discovery Service**:

- **`frontend/`**: Next.js 16 (App Router) + React 19 + TypeScript + Tailwind CSS v4 (unifying the **Atelier** light and **Nocturne** dark themes + Three.js 3D exhibition room).
- **`backend/`**: Java 21 + Spring Boot 3.5.x single deployable modular monolith divided into the 9 SRS subsystems (`identity`, `artwork`, `sales`, `auction`, `exhibition`, `discovery`, `trust`, `communication`, `admin`), backed by PostgreSQL 17 and Flyway.
- **`discovery/`**: Python 3.12 + FastAPI service handling visual similarity and recommendation scoring behind an authenticated internal REST contract (`X-Internal-Token`), with automatic PostgreSQL fallback in `backend/`.
- **`docs/`**: Architecture notes, OpenAPI / internal discovery contracts (`ART-119`), decision log (`ART-118`), and setup guide.

## Prerequisites

- **Docker & Docker Compose** (recommended for running PostgreSQL 17 and Mailpit)
- **Node.js 24 LTS** + `npm`
- **Java 21+** (Maven Wrapper `./mvnw` / `mvnw.cmd` is included—no global Maven required)
- **Python 3.12+** (only needed if running `discovery/` outside Docker)

## Quick Start

1. **Configure environment variables:**
   ```bash
   cp .env.example .env
   ```
2. **Start infrastructure (PostgreSQL 17 + Mailpit + Discovery):**
   ```bash
   docker compose up -d postgres mailpit discovery
   ```
   - PostgreSQL: `localhost:5432`
   - Mailpit Web Inbox: `http://localhost:8025`
   - Discovery FastAPI Docs: `http://localhost:8001/docs`
3. **Start the Spring Boot backend:**
   ```bash
   cd backend
   ./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
   ```
   - Health check: `http://localhost:8080/api/v1/health`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
4. **Start the Next.js frontend:**
   ```bash
   cd frontend
   cp .env.example .env.local
   npm install
   npm run dev
   ```
   - App: `http://localhost:3000`
   - 3D Exhibition Room: `http://localhost:3000/exhibitions/ex1/room`

Or run the entire stack in Docker:
```bash
docker compose up --build
```

## Documentation

- [Setup & External Services Guide](docs/setup.md)
- [Architecture & Module Boundaries](docs/architecture.md)
- [Decision Log](docs/decisions.md)
- [API Contracts](docs/api/openapi.yaml)
- [Contributing & Git Workflow](CONTRIBUTING.md)
