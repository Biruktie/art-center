# ArtCenter Architecture

## 1. System Topology

```text
Browser ──HTTPS──▶ Next.js 16 (App Router, :3000)
                      │  (/api/* proxy rewrite)
                      ▼
               Spring Boot 3.5 Modular Monolith (:8080)
                 ├── JDBC ──────────────▶ PostgreSQL 17 (:5432)
                 ├── Internal REST ─────▶ Python FastAPI Discovery (:8001)
                 ├── HTTPS API ─────────▶ Cloudinary (Media Storage)
                 ├── SMTP / TLS ────────▶ Mailpit (dev) / Brevo (demo)
                 └── HTTPS API ─────────▶ AfroMessage / Console (SMS OTP)
```

## 2. Backend Modular Monolith Subsystems (`com.artcenter.*`)

| Package | SRS Subsystem | Primary Jira Epics | Key Responsibilities |
|---|---|---|---|
| `identity` | User & Identity Management | `ART-1`, `ART-2`, `ART-7` | Registration, email & SMS OTP verification, JWT cookies, Google OAuth2, multi-role accounts, artist/curator onboarding, institutional verification & representatives |
| `artwork` | Artwork Management | `ART-3`, `ART-105` | Draft/Published/Archived lifecycle, sale availability & auction participation dimensions, authenticity declarations, sensitive change reviews, media upload adapter |
| `sales` | Sales & Commissions | `ART-4` | Artwork inquiries, commission proposals/agreements/progress, manual & agreement reservations, transaction tracking & mutual completion |
| `auction` | Auction Management | `ART-5` | Auction creation/pricing validation, atomic bidding (`SELECT ... FOR UPDATE`), bid withdrawal, scheduled open/close, buy-now, winner deadlines, outage intervention |
| `exhibition` | Exhibition Management | `ART-6` | Proposals, curated exhibitions, open calls, invitations, selection decisions, visibility enforcement, 2D & 3D room exhibition feeds |
| `discovery` | Discovery & Recommendation | `ART-8`, `ART-106` | Unified search, filtering/sorting, trending/popularity, activity feeds, Python discovery client with automatic PostgreSQL fallback |
| `trust` | Trust & Moderation | `ART-9` | Post-completion reviews, verification badge projection, reports, enforcement actions, moderation appeals |
| `communication` | Communication | `ART-10`, `ART-11` | Internal conversations/messages, inbox archiving, user blocking, notification inbox, preferences & email dispatch |
| `admin` | Platform Administration | `ART-11`, `ART-2`, `ART-7`, `ART-9` | Review queues, suspensions/revocations, immutable audit trail (`ART-99`), personal data export/deletion, exceptional interventions |

## 3. Cross-Cutting Engineering Guarantees

- **Authentication & CORS:** Next.js proxies `/api/*` to Spring Boot (`BACKEND_INTERNAL_URL`), keeping `HttpOnly` JWT access/refresh cookies same-origin in the browser.
- **Commercial Exclusivity (`FR-OPS-004`, `NFR-R02`):** Reservations, direct purchase agreements, bids, and buy-now operations execute inside `@Transactional` boundaries using PostgreSQL row locks (`PESSIMISTIC_WRITE`) and `Idempotency-Key` tracking.
- **Non-Blocking Discovery (`ART-106`):** `discovery/` is isolated behind `X-Internal-Token` and a 2.5s timeout. Core search, browse, and marketplace flows remain 100% functional if `discovery/` is unavailable.
