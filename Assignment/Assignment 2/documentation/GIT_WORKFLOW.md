# Git workflow

## Branches
Work started on the repository's existing `main` branch. The base application was committed first. The search work was developed separately on `feature/student-search`, then merged to `main` with a no-fast-forward merge so the branch collaboration remains visible in history.

A second branch, `conflict/menu-details`, was created from `main` to demonstrate a merge conflict. Both it and `main` changed the same menu-title line in `StudentRecordApp/src/main/java/com/hcl/student/Main.java`. Each branch was committed before merging, which created a real conflict.

## Commits and merge
The search branch added a `searchStudent` method that uses the existing ID lookup helper and prints either the matching record or a not-found message. The branch was merged into `main`; the merge commit preserves both the branch and its work in the graph. The conflict merge was resolved by choosing the concise final title `Student Records App` and retaining all menu options and application features. The resolved file was committed.

See `COMMIT_HISTORY.md` for actual commit IDs and `COMMAND_OUTPUT.md` for repository evidence.

## GitHub synchronization
The project uses its existing `origin` remote; no new repository was created. `git fetch origin` checks the remote for newer commits without changing the working tree. `git pull --ff-only origin main` can update local `main` when it can advance cleanly. After reviewing that the local branch is based on the current remote, `git push origin main` shares the committed Assignment 2 work. A push sends commits, not uncommitted files. `git status` and `git log origin/main..main` show pending local commits; `git log main..origin/main` shows commits available only on the remote.

The actual fetch/push result for this work is recorded in `COMMAND_OUTPUT.md`. Pre-existing unrelated changes in the repository were not staged as part of Assignment 2.
