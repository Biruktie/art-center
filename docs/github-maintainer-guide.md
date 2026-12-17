# GitHub Repository Owner & Team Workflow Guide (`main` + `dev`)

Written specifically for managing ArtCenter's central repository cleanly without needing deep GitHub experience.

**Branch model at a glance:**
- **`main`** = Stable, demo-ready / final submission branch (protected; only updated from `dev`).
- **`dev`** = Team integration branch & GitHub Default branch (protected; all teammates branch from `dev` and open PRs into `dev`).
- **`feat/...`, `fix/...`** = Teammate working branches (merged into `dev`, then deleted).

---

## Part 1: One-Time GitHub Setup (Do This Once as Repo Owner)

### 1. Create the Central Repository on GitHub
1. Log into [github.com](https://github.com) and click **`+`** (top right) → **New repository**.
2. Set **Repository name** to `art-center`.
3. Choose **Private** (or **Public** if required by your course).
4. **Do NOT check** "Add a README", "Add .gitignore", or "Choose a license" — this local folder already has them.
5. Click **Create repository**.

### 2. Push Both `main` and `dev` to GitHub
Open PowerShell in `C:\other\art-center` and run:
```powershell
Set-Location "C:\other\art-center"
git remote add origin https://github.com/<your-username>/art-center.git
git push -u origin main dev
```
*(If Git asks you to sign in, click "Sign in with your browser" in the popup.)*

### 3. Set `dev` as the Default Branch on GitHub
This ensures teammates automatically clone `dev` and new PRs target `dev` instead of `main`:
1. In your GitHub repo, go to **Settings** → **General**.
2. Scroll to **Default branch**, click the switch icon (`⇄`), choose **`dev`**, and click **Update**.

### 4. Invite Your 5 Teammates
1. Go to **Settings** → **Collaborators** → **Add people**.
2. Add all 5 teammates by their GitHub username or email.
3. Have each teammate accept the invite and run:
   ```bash
   git clone https://github.com/<your-username>/art-center.git
   ```
   *(Because `dev` is the default branch, their clone starts directly on `dev`.)*

### 5. Protect BOTH `dev` and `main`
Go to **Settings** → **Branches** → click **Add classic branch protection rule** (create **two** rules):

**Rule 1 — Protect `dev` (Daily Collaboration):**
- **Branch name pattern:** `dev`
- Check **Require a pull request before merging** → set **Required approvals** to **`1`**.
- Check **Require status checks to pass before merging** → once your first PR runs `.github/workflows/ci.yml`, search and select:
  - `Frontend (Next.js)`
  - `Backend (Spring Boot)`
  - `Discovery (FastAPI)`

**Rule 2 — Protect `main` (Final / Milestone Releases):**
- **Branch name pattern:** `main`
- Check **Require a pull request before merging** → set **Required approvals** to **`1`**.
- Check **Require status checks to pass before merging** → select the same 3 CI checks.
- *(Optional)* Restrict who can push/merge so only you promote verified `dev` releases into `main`.

---

## Part 2: Your Role as Repo Maintainer

### A. Daily Review & Merge (Teammate Feature Branch → `dev`)
1. Open the **Pull requests** tab on GitHub and confirm the PR says **`<teammate-branch> → dev`** (if they accidentally aimed at `main`, click **Edit** next to the PR title and change the base branch to `dev`).
2. Wait for green checkmarks on **Frontend**, **Backend**, and **Discovery** CI checks at the bottom.
3. Click **Files changed** and do a quick 2-minute sanity check:
   - No `.env`, `.env.local`, API keys, `node_modules/`, `target/`, `.next/`, or `.venv/` committed.
   - Backend modules only call each other's `application/` services—never another module's `infrastructure/` repository.
   - New DB scripts use timestamped Flyway names (`V<YYYYMMDDHHmm>__ART_xx_desc.sql`).
   - New/changed REST endpoints match `docs/api/openapi.yaml`.
4. Click **Review changes** → **Approve** → **Submit review**.
5. Click the merge dropdown and choose **Squash and merge** (keeps `dev` clean with 1 commit per Jira ticket).
6. Click **Delete branch**.

### B. Milestone / Sprint Release (`dev` → `main`)
At the end of every sprint (roughly every 3–5 days once features are tested together on `dev`):
1. Pull `dev` locally, run all tests + `docker compose up --build`, and verify core flows work cleanly.
2. On GitHub, click **Pull requests → New pull request**:
   - **base:** `main` ← **compare:** `dev`
3. Wait for all 3 CI checks to turn green.
4. Click the merge dropdown and select **Create a merge commit** *(important: do **NOT** use "Squash and merge" when merging `dev` → `main`, otherwise Git history diverges and causes duplicate conflicts on the next milestone PR)*.
5. Do **NOT** delete `dev`.

---

## Part 3: Daily Git Commands for Every Teammate

### Starting a New Jira Ticket
Always branch off up-to-date `dev`:
```bash
git checkout dev
git pull origin dev
git checkout -b feat/ART-34-artwork-drafts
```

### Saving & Pushing Work
```bash
git status
git add .
git commit -m "feat(ART-34): implement draft artwork endpoint"
git push -u origin feat/ART-34-artwork-drafts
```
Then open GitHub → click **Compare & pull request** → verify **base: `dev`** → link Jira ticket `ART-XX` → **Create pull request**.

### Updating Your Feature Branch When `dev` Moves Ahead
Run once or twice a day so conflicts stay small:
```bash
git checkout dev
git pull origin dev
git checkout feat/ART-34-artwork-drafts
git merge dev
```
If Git shows **`CONFLICT (content)`**:
1. Open the conflicted file(s) in VS Code or IntelliJ and resolve the `<<<<<<<` / `=======` / `>>>>>>>` markers cleanly.
2. Re-run tests locally (`npm run typecheck`, `./mvnw test`, or `pytest`).
3. Finish and push:
   ```bash
   git add .
   git commit -m "chore: merge dev into feat/ART-34-artwork-drafts"
   git push
   ```

### Emergency Fix: "I Accidentally Committed Locally to `dev` or `main`!"
Do **not** force push. Move your local commit onto a feature branch cleanly:
```bash
git branch feat/ART-XX-my-work     # saves your work onto a new branch
git reset --hard origin/dev        # resets local dev back to clean GitHub state
git checkout feat/ART-XX-my-work   # switches to your branch with your work intact
git push -u origin feat/ART-XX-my-work
```
