# SportX GitHub Branch and Repository Hygiene

## Branch Cleanup Results

- **Repository Root:** `C:\Users\prahu\OneDrive\Desktop\HCL-Training`
- **Active Branch:** `main` (tracking `origin/main`)
- **Deleted Merged Local Branches (verified `0` unique commits vs `main` via `git rev-list main..<branch>` before safe `git branch -d`):**
  - `backup-before-day2-split` (`0f988fd`)
  - `conflict/menu-details` (`7268dc2`)
  - `conflict/student-directory` (`60a591c`)
  - `conflict/student-portal` (`6703d05`)
  - `feature/assignment-3-student-records` (`e8f50a3`)
  - `feature/student-search` (`83a2032`)
- **Preserved Unmerged & Remote Branches:**
  - `feature-rebase` (local, unmerged unique work preserved)
  - `feature/day5-inheritance-polymorphism` and `origin/feature/day5-inheritance-polymorphism` (unmerged unique work preserved)
  - `origin/main`

## `.gitignore`, `.dockerignore`, CI, and Secret Safety

- `.gitignore` excludes `.env`, `.env.*` (except `.env.example`), `.m2/`, `.maven-home/`, `target/`, `node_modules/`, `dist/`, and logs.
- `.dockerignore` files added at `Sports_tournament/`, `Sports_tournament/backend/`, and `Sports_tournament/frontend/`.
- `.github/workflows/sportx-ci.yml` added for JDK 21 backend tests/packaging and Node 20 frontend production build.
- Real MySQL/JWT secrets reside strictly in `%LOCALAPPDATA%\SportX\sportx.env` outside the repository.
- Unrelated workspace changes outside `Sports_tournament/` remain unstaged and untouched.
