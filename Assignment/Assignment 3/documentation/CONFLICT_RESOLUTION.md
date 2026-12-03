# Conflict Resolution

## Why the conflict happened

The branches `conflict/student-portal` and `conflict/student-directory` both started from the same `main` commit. Each changed the same title line in `StudentRecordApp.java` and saved the edit in a separate commit. When the second branch was merged, Git could not select one version automatically and reported a content conflict.

## Competing changes

The first branch contained:

```java
System.out.println("Student Record Application - Student Portal");
```

The second branch contained:

```java
System.out.println("Student Record Application - Student Directory");
```

Git marked the merge region with `<<<<<<< HEAD`, `=======`, and `>>>>>>> conflict/student-directory`. Those markers were removed as part of the resolution.

## Final resolved code

```java
System.out.println("Student Record Application - Student Portal and Directory");
```

This keeps the shared title while retaining the intent of both branch edits. The application menu and student operations remain intact. The resolved file was committed on `main`; the actual merge and status output is in `COMMAND_OUTPUT.md`.
