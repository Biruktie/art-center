# ArtCenter Architecture

## 1. System Topology

```text
Browser ──HTTPS──▶ Next.js 16 (App Router, :3000)
                      │  (/api/* runtime Route Handler -> BACKEND_INTERNAL_URL)
                      ▼
               Spring Boot 3.5 Modular Monolith (:8080)
                 ├── JDBC ──────────────▶ PostgreSQL 17 (:5432)
                 ├── Internal REST ─────▶ Python FastAPI Discovery (:8001)
                 ├── HTTPS API ─────────▶ Cloudinary (Media Storage / Local dev)
                 ├── SMTP / TLS ────────▶ Mailpit (dev) / Brevo (demo)
                 └── HTTPS API ─────────▶ AfroMessage / Console (SMS OTP)
```

## 2. Backend Modular Monolith Subsystems (`com.artcenter.*`)

Each package inside `backend/src/main/java/com/artcenter/` follows a strict 4-layer boundary (`api/`, `application/`, `domain/`, `infrastructure/`). Cross-module calls must go through `application/` facades or Spring `ApplicationEvent`s—never another module's `infrastructure/` repository.

| Package | SRS Subsystem | Primary Jira Epics | Primary Jira Owners (Stories & Tasks) | Paired Frontend Routes |
| --- | --- | --- | --- | --- |
| `identity` | User & Identity + Onboarding & Institutions | `ART-1`, `ART-2`, `ART-7` | **Obssa Degefu** (`ART-1`), **Dagimawi Ephrem** (`ART-2`, `ART-7`, `ART-108`) | `(auth)/*`, `(workspace)/apply`, `/artists/[id]` |
| `artwork` | Artwork Management | `ART-3`, `ART-105` | **Natanim Ketsela** (`ART-3`, `ART-104`, `ART-105`) | `(workspace)/studio`, `(public)/artworks/[id]` |
| `sales` | Direct Sales & Commissions | `ART-4` | **Abelmekuria357** (`ART-4`) | `(public)/artworks/[id]`, `(workspace)/messages` |
| `auction` | Auctions & Bidding | `ART-5` | **Biruktawit Asebelign** (`ART-5`) | `(public)/auctions`, `(public)/auctions/[id]` |
| `exhibition` | Exhibition Management | `ART-6` | **Natanim Ketsela** (`ART-6`) | `(public)/exhibitions`, `/exhibitions/[id]`, `(immersive)/exhibitions/[id]/room` |
| `discovery` | Discovery & Recommendation | `ART-8`, `ART-106` | **Aaronabiyu07** (`ART-8`, `ART-106`), **Obssa Degefu** (`ART-74`, `ART-76`) | `(public)/`, `(public)/explore`, `(workspace)/feed` |
| `trust` | Trust & Moderation | `ART-9` | **Abelmekuria357** (`ART-80..82`, `ART-117`), **Biruktawit Asebelign** (`ART-83..85`) | `/artists/[id]`, `/artworks/[id]`, `(workspace)/dashboard` |
| `communication` | Communication & Notifications | `ART-10`, `ART-11` | **Abelmekuria357** (`ART-10`), **Aaronabiyu07** / **Obssa Degefu** / **Biruktawit Asebelign** (`ART-92..96`) | `(workspace)/messages`, `(workspace)/dashboard` |
| `admin` | Platform Administration, Audit & Privacy | `ART-11`, `ART-2`, `ART-7`, `ART-9` | **Biruktawit Asebelign** (`ART-99..101`), **Obssa Degefu** (`ART-97..98`), **Dagimawi Ephrem** (`ART-28`, `ART-66`, `ART-68`) | `(workspace)/dashboard` |

## 3. Cross-Cutting Engineering Guarantees

- **Same-Origin Authentication & Cookies (`ART-16`, `ART-18`):** Next.js proxies `/api/*` via [route.ts](../../frontend/src/app/api/%5B...path%5D/route.ts) at request time using `BACKEND_INTERNAL_URL`, keeping `HttpOnly` JWT access/refresh cookies same-origin in the browser.
- **Commercial Exclusivity (`FR-OPS-004`, `ART-50`, `ART-100`):** Reservations, commission agreements, auction bids, and Buy-Now flows execute inside `@Transactional` methods backed by PostgreSQL `PESSIMISTIC_WRITE` row locks (`SELECT ... FOR UPDATE`) and `idempotency_keys`.
- **Conflict-Free Parallel Schema Evolution (`ART-104`):** `spring.flyway.out-of-order=true` is enabled; every new migration uses UTC timestamp naming (`V<YYYYMMDDHHmm>__ART_<ticket>_<desc>.sql`).
- **Non-Blocking Discovery (`ART-106`):** `discovery/` sits behind `X-Internal-Token` with a 2.5s client timeout (`PythonDiscoveryClient.java`). Marketplace browse, search, and listings fall back to PostgreSQL queries if `discovery/` is unavailable.
