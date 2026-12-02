# Git Fundamentals and Collaboration

## Objective
Build a beginner friendly Java student record application and demonstrate Git branching, merging, conflict resolution, and GitHub synchronization.

## Project overview
`StudentRecordApp` is a Java 21 Maven command line application. Student records are kept in memory while the program is running; no database or external dependency is needed.

## Features implemented
- Add a student ID, name, and marks.
- List all registered students.
- Find one student by ID.
- Reject duplicate IDs and marks outside 0–100.
- Demonstrate a feature branch, a merge, and a resolved merge conflict.

## Technologies used
Java 21, Maven, Git, GitHub.

## How the application works
Run from `StudentRecordApp` with `mvn clean package`, then `mvn exec:java -Dexec.mainClass="com.hcl.student.Main"`. Choose a menu number and follow the prompts. Records exist only for the current run. The `exec-maven-plugin` is configured in the Maven project file.

See [Git workflow](documentation/GIT_WORKFLOW.md), [commit history](documentation/COMMIT_HISTORY.md), [conflict resolution](documentation/CONFLICT_RESOLUTION.md), and [command evidence](documentation/COMMAND_OUTPUT.md).
