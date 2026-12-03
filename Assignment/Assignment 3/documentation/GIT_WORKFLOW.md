# Git Workflow

This assignment uses the existing HCL-Training repository and its `origin` remote. The Maven project is in `Assignment/Assignment 3/StudentRecordApp`; no nested Git repository was created. Work outside Assignment 3 that was already present in the workspace was kept unstaged.

## Feature branch and merge

The branch `feature/assignment-3-student-records` was created from `main`. It received the initial application/documentation commit, then a second commit added a student-count menu option. The feature branch was merged into `main` with a non-fast-forward merge commit. Exact commit IDs and command results are in `COMMAND_OUTPUT.md` and `COMMIT_HISTORY.md`.

## Conflict demonstration

Two branches, `conflict/student-portal` and `conflict/student-directory`, were created from the same `main` commit. Each changed the same application title line and committed the change separately. The portal branch was merged first. Merging the directory branch then produced a genuine content conflict in `StudentRecordApp.java`.

The conflict was resolved by keeping both ideas in a combined title. The resolved file was staged and committed after checking that no conflict markers remained. See `CONFLICT_RESOLUTION.md` for the competing lines and final code.

## GitHub push, pull, and synchronization

The existing `origin` URL was inspected and reused. The workflow fetched from `origin`, checked local and remote branch status, attempted a normal pull if possible, and pushed the new `main` commits without force. Exact outputs are recorded in `COMMAND_OUTPUT.md`. The assignment commits are pushed only if GitHub accepted the normal push; unrelated dirty workspace files were never staged.
