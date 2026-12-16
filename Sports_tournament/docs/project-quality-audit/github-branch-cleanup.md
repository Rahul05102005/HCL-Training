# SportX GitHub Branch and Repository Hygiene

## Branch Inspection

- **Repository Root:** `C:\Users\prahu\OneDrive\Desktop\HCL-Training`
- **Active Branch:** `main` (tracking `origin/main`)
- **Merged Local Branches:** `backup-before-day2-split`, `conflict/menu-details`, `conflict/student-directory`, `conflict/student-portal`, `feature/assignment-3-student-records`, `feature/student-search`
- **Unmerged Branches with Unique Commits:** `feature-rebase`, `feature/day5-inheritance-polymorphism` (and remote `origin/feature/day5-inheritance-polymorphism`)

No branches were deleted because the existing local/remote branches represent HCL training exercises and reference checkpoints; no history was rewritten and no force-push was used.

## `.gitignore` and Secret Safety

- Removed accidental bare `backend/` and `database/` entries from the repository root `.gitignore` so SportX backend and database source files are tracked properly.
- Kept `.m2/`, `.maven-home/`, `target/`, `node_modules/`, `dist/`, `.env`, `.env.*` (except `.env.example`), and logs ignored.
- Confirmed actual MySQL and JWT secrets reside strictly in `%LOCALAPPDATA%\SportX\sportx.env` outside the repository.
- Unrelated training work outside `Sports_tournament/` is left untouched and excluded from staging.
