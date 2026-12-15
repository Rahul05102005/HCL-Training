# GitHub branch and repository review

## Branch status

At review time, the repository root is `C:\Users\prahu\OneDrive\Desktop\HCL-Training`; current branch is `main`, aligned with `origin/main`. Six local branches are already merged: `backup-before-day2-split`, `conflict/menu-details`, `conflict/student-directory`, `conflict/student-portal`, `feature/assignment-3-student-records`, and `feature/student-search`. Two local branches contain unique commits: `feature-rebase` and `feature/day5-inheritance-polymorphism`. The latter is also present remotely as `origin/feature/day5-inheritance-polymorphism` and is not merged to main.

No branches were deleted. Although six are merged, their names indicate HCL training exercises and backup references; they cannot be confirmed obsolete from Git ancestry alone. The two unmerged lines of work were explicitly retained. No history rewrite or force push was used.

## Working tree and secrets

The working tree contains unrelated training SQL, assessment output/screenshots, core-java work, frontend styling/index files, and syllabus docs. They were not staged. `.gitignore` excludes `.env`, local config, build output, logs, IDE files, and generated artifacts; only the placeholder `.env.example` is tracked. The SportX frontend `.env` is ignored.

## Verification and limits

Branch ancestry was inspected with `git branch --merged` and `--no-merged`; remote refs currently include `origin/main` and the unmerged day-5 feature. Branch cleanup was limited to documenting safe candidates; no branch deletion was performed because training intent cannot be ruled out.
