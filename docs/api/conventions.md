# ArtCenter REST API & Schema Conventions (`ART-119`)

Follow these rules across all 9 backend modules (`backend/`) and frontend API consumers (`frontend/`) so teammates can integrate without guesswork.

## 1. Base URLs & Proxy Behavior

| Caller | Base URL | Notes |
| --- | --- | --- |
| **Next.js Client / Server** | `/api/v1/...` | Runtime Route Handler at `frontend/src/app/api/[...path]/route.ts` forwards to `BACKEND_INTERNAL_URL` |
| **Spring Boot Direct (Swagger / Postman)** | `http://localhost:8080/api/v1/...` | Live OpenAPI JSON at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| **Python Discovery (Internal only)** | `http://localhost:8001/v1/...` | Called only by `backend/` with `X-Internal-Token`; never expose directly to browser |

## 2. Standard Request / Response Formats

- **JSON Property Casing:** `camelCase` (`firstName`, `priceEtb`, `artistId`).
- **Identifiers:** UUID v4 strings (`36` chars).
- **Timestamps:** ISO-8601 UTC strings (`2026-12-16T13:10:24Z`), stored in PostgreSQL `TIMESTAMPTZ`.
- **Currency:** Always Ethiopian Birr (`ETB`), named with the `Etb` suffix (`priceEtb`, `startingPriceEtb`, `amountEtb`) as JSON numbers (`BigDecimal` in Java).
- **Pagination Envelope:** Every paginated endpoint accepts `page` (`0`-based, default `0`) and `size` (default `20`, max `100`) and returns:
  ```json
  {
    "items": [],
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
  ```
- **Standard Error Envelope (`ApiError`):** Rendered automatically by `GlobalExceptionHandler.java`:
  ```json
  {
    "timestamp": "2026-12-16T13:10:24Z",
    "status": 409,
    "error": "Conflict",
    "code": "ARTWORK_ALREADY_RESERVED",
    "message": "Artwork is currently reserved by another buyer.",
    "path": "/api/v1/artworks/...",
    "fieldErrors": {}
  }
  ```

## 3. Authentication, Security & Idempotency

- **Session Cookies:** `/api/v1/auth/login` sets `HttpOnly`, `SameSite=Lax` cookies (`artcenter_access`, `artcenter_refresh`). Frontend always calls `apiFetch(...)` with `credentials: "include"` — never store JWTs in `localStorage`.
- **Role Enforcement:** Verified via `@PreAuthorize` / security checks on active role + verified status (`emailVerified && phoneVerified`) for privileged actions.
- **Commercial Idempotency (`idempotency_keys` table):** `POST /auctions/{id}/bids`, `POST /auctions/{id}/buy-now`, and `POST /artworks/{id}/reserve` require an `Idempotency-Key: <uuid>` header and execute inside `@Transactional` blocks with PostgreSQL `PESSIMISTIC_WRITE` row locks (`SELECT ... FOR UPDATE`).

## 4. Flyway Migration Naming (Conflict-Free for 6 Devs)

Never use sequential `V2__`, `V3__` numbers — two teammates will pick `V2` and fail to merge.

Instead, use **timestamped filenames**:
```text
V<YYYYMMDDHHmm>__ART_<ticket>_<short_description>.sql
Example:
V202612181430__ART_13_verification_tokens.sql
```
`spring.flyway.out-of-order=true` is enabled in `application.yml`, so migrations merged from different feature branches apply cleanly on teammates' local PostgreSQL databases.

## 5. TypeScript Type Sync Workflow

1. Backend author adds/updates Spring Boot controller + DTOs + Flyway migration + `docs/api/openapi.yaml`.
2. Backend author lists changed endpoints and sample payloads in the PR description.
3. Paired Frontend author adds matching TypeScript interfaces in `frontend/src/types/api.ts` and calls them via `frontend/src/lib/api/client.ts` (`apiFetch`).
