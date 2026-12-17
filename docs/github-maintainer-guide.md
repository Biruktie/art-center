# GitHub Repository Owner & Team Workflow Guide

Written specifically for managing ArtCenter's central repository cleanly without needing deep GitHub experience. Follow each section step by step.

---

## Part 1: One-Time GitHub Setup (Do This Once as Repo Owner)

### 1. Create the Central Repository on GitHub
1. Log into [github.com](https://github.com) and click **`+`** (top right) → **New repository**.
2. Set **Repository name** to `art-center`.
3. Choose **Private** (or **Public** if required by your course).
4. **Do NOT check** "Add a README", "Add .gitignore", or "Choose a license" — this local folder already has them.
5. Click **Create repository**.

### 2. Push This Local Repository to GitHub
Open PowerShell in `C:\other\art-center` and run the commands shown on your new GitHub page:
```powershell
Set-Location "C:\other\art-center"
git remote add origin https://github.com/<your-username>/art-center.git
git branch -M main
git push -u origin main
```
*(If Git asks you to sign in, click "Sign in with your browser" in the popup.)*

### 3. Invite Your 5 Teammates
1. In your GitHub repo, open **Settings** → **Collaborators** (left sidebar).
2. Click **Add people** and add all 5 teammates by their GitHub username or email.
3. Have each teammate accept the email invite and run:
   ```bash
   git clone https://github.com/<your-username>/art-center.git
   ```

### 4. Protect the `main` Branch (Prevents Broken Code)
This is the single most important safety net for a 6-person team:
1. Go to **Settings** → **Branches** → click **Add classic branch protection rule** (or **Rules → Rulesets → New branch ruleset** targeting `main`).
2. Under **Branch name pattern**, type `main`.
3. Enable these checkboxes:
   - **Require a pull request before merging** → set **Required approvals** to **`1`** (so no one pushes straight to `main` and a second pair of eyes checks every change).
   - **Require status checks to pass before merging** → search for and select the 3 CI jobs from `.github/workflows/ci.yml` once the first PR runs:
     - `Frontend (Next.js)`
     - `Backend (Spring Boot)`
     - `Discovery (FastAPI)`
   - **Do not allow bypassing the above settings** *(recommended, or keep unchecked only if the team lead needs emergency override)*.
4. Click **Create** / **Save changes**.

---

## Part 2: Your Daily Role as Repo Maintainer

Whenever a teammate finishes a Jira ticket (`ART-XX`), they push a branch and open a **Pull Request (PR)** on GitHub.

### How to Review & Merge a Teammate's PR (5-Minute Checklist)
1. Open the **Pull requests** tab on GitHub and click the open PR.
2. Check the **Checks** section at the bottom:
   - Wait for green checkmarks on **Frontend (Next.js)**, **Backend (Spring Boot)**, and **Discovery (FastAPI)**.
   - If any check is red (`X`), click **Details** to read the error and ask the author to fix it before reviewing further.
3. Click **Files changed** (top tab inside the PR) and skim quickly:
   - No `.env`, `.env.local`, passwords, API keys, `node_modules/`, `target/`, `.next/`, or `.venv/` committed.
   - If a backend developer touched another module, they only imported `application/` services — not another module's `infrastructure/` repository.
   - If they added a DB table, they used a timestamped Flyway script (`V2026...__ART_xx_desc.sql`) rather than `V2__...`.
   - If they added/changed an endpoint, `docs/api/openapi.yaml` was updated too.
4. Click **Review changes** → select **Approve** → **Submit review**.
5. Click the dropdown arrow on **Merge pull request** and choose **Squash and merge** (recommended: keeps `main` history clean with one commit per Jira ticket).
6. Click **Delete branch** right after merging so GitHub stays tidy.

### Weekly 10-Minute Repo Hygiene
- Check that no PR sits open for more than **2–3 days** (big, long-lived branches cause painful merge conflicts).
- Remind teammates every morning: **"Pull `main` into your branch before starting new work."**

---

## Part 3: How Every Teammate Works Day-to-Day (Copy-Paste Git Recipes)

### Starting a New Jira Ticket
Always start from an up-to-date `main` branch:
```bash
git checkout main
git pull origin main
git checkout -b feat/ART-34-artwork-drafts
```

### Saving & Pushing Work
```bash
git status
git add .
git commit -m "feat(ART-34): implement draft artwork endpoint"
git push -u origin feat/ART-34-artwork-drafts
```
Then open GitHub → click the yellow **"Compare & pull request"** banner → fill in the PR template → link your Jira ticket `ART-XX` → **Create pull request**.

### Updating Your Feature Branch When `main` Moves Ahead
Do this once or twice a day while working on a ticket:
```bash
git checkout main
git pull origin main
git checkout feat/ART-34-artwork-drafts
git merge main
```
If Git reports **`CONFLICT (content)`**:
1. Open the file(s) listed by Git (in VS Code or IntelliJ, click **Accept Current / Incoming / Both** cleanly).
2. Remove any leftover `<<<<<<<`, `=======`, `>>>>>>>` markers.
3. Run the affected tests locally (`npm run typecheck`, `./mvnw test`, or `pytest`).
4. Finish the merge:
   ```bash
   git add .
   git commit -m "chore: merge main into feat/ART-34-artwork-drafts"
   git push
   ```

### Emergency Fix: "I Accidentally Committed to `main`!"
Do **not** force push. Move your commit onto a feature branch before pushing:
```bash
git branch feat/ART-XX-my-work     # saves your commit on a new branch
git reset --hard origin/main       # puts local main back to clean state
git checkout feat/ART-XX-my-work   # switches to your branch with your work intact
git push -u origin feat/ART-XX-my-work
```
