# Git Workflow

This assignment uses the existing HCL-Training Git repository. The project is kept inside that repository; no nested repository is created.

## Feature branch and merge

The application was added on a separate feature branch. A small record-count feature was implemented and committed there, then the feature branch was merged into the main working branch. The exact branch names, commit IDs, and merge output are recorded in `COMMAND_OUTPUT.md` and `COMMIT_HISTORY.md`.

## Commits

Each commit records one meaningful step. The commit history was generated from Git after the work was committed; it is not a sample or fabricated history. See `COMMIT_HISTORY.md`.

## Conflict demonstration

Two branches were created from the same base. Each changed the same line in a shared project file and committed separately. Merging the branches produced Git conflict markers because Git could not choose between both edits. The conflict was resolved by combining the intended content, then committed. Details and the final resolved code are in `CONFLICT_RESOLUTION.md`.

## GitHub push, pull, and synchronization

The existing `origin` remote was inspected and reused. The local branch was compared with its remote tracking branch, remote updates were fetched, and a fast-forward pull was attempted where applicable. Assignment commits were pushed without force. The recorded command results, including any access or network limitations, are in `COMMAND_OUTPUT.md`.
