# Commit History

These are actual commits from the existing HCL-Training repository. The hashes and messages below were captured with `git log --graph --oneline --decorate` after the conflict resolution commit. The later documentation commit is also visible in the repository's live `git log`.

```text
6986dca Resolve student title merge conflict
60a591c Set application title on student directory branch
85b68ff Merge student portal title branch
6703d05 Set application title on student portal branch
1e417d6 Merge Assignment 3 student record feature
e8f50a3 Add student count menu feature
b1b2e7e Add Java 21 student record app and assignment docs
```

## Important changes

- `b1b2e7e` adds the Java 21 Maven project and assignment documentation.
- `e8f50a3` adds the student-count menu feature on `feature/assignment-3-student-records`.
- `1e417d6` merges the feature branch into `main`.
- `6703d05` and `60a591c` are separate competing title changes from the two conflict branches.
- `85b68ff` merges the first conflict branch; the next merge produces the conflict.
- `6986dca` records the resolution that combines both title ideas.

The full graph, including branch names, appears in `COMMAND_OUTPUT.md`.
