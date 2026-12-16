# Contributing to ArtCenter

## 1. Git & Branching Workflow (GitHub Flow)

To move fast without breaking integration across six teammates:

1. **`main` is always runnable.** Never push directly to `main`.
2. Create a short-lived branch from `main` referencing your Jira key (`ART-XX`):
   ```bash
   git checkout -b feat/ART-34-artwork-drafts
   ```
   Prefixes: `feat/`, `fix/`, `docs/`, `chore/`, `test/`.
3. Keep PRs focused and merge every 1–2 days.
4. **Pull Request requirements:**
   - Title or commits include the Jira ticket key (e.g., `feat(ART-34): create draft artwork endpoint`).
   - CI checks pass (`frontend` lint/typecheck/build, `backend` tests, `discovery` ruff/pytest).
   - At least **1 peer review approval** before **Squash and merge**.

## 2. Commit Message Convention

Use Conventional Commits with the Jira issue key:
```text
feat(ART-13): add user registration endpoint
fix(ART-50): enforce pessimistic lock on bid submission
docs(ART-119): update auction endpoints in openapi.yaml
```

## 3. Modular Monolith Rules (`backend/`)

All 9 SRS subsystems live inside `com.artcenter.<module>`:
`identity`, `artwork`, `sales`, `auction`, `exhibition`, `discovery`, `trust`, `communication`, `admin`.

Each module uses 4 layers:
- `api/` — REST controllers & validated DTOs
- `application/` — transactional services & public module facade
- `domain/` — JPA entities, enums, domain invariants
- `infrastructure/` — Spring Data repositories & external adapters

**Strict boundary rule:** Module `A` may only depend on Module `B`'s `application/` services (or Spring `ApplicationEvent`s). **Never** inject another module's `infrastructure/` repository directly.

## 4. Contract-First API Changes (`ART-119`)

Before changing a REST request/response shape:
1. Update `docs/api/openapi.yaml` (or Springdoc annotations and regenerate).
2. Notify the frontend/backend teammate working on the paired feature in your PR description.

## 5. Secrets Hygiene

Never commit `.env`, `.env.local`, API keys, passwords, or OAuth secrets. Always place new variable names in `.env.example` with safe dummy values.
