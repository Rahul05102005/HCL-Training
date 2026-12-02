# Command output and verification evidence

These are condensed excerpts from commands actually run in the existing repository. The conflict excerpt is from Git's merge result; the application excerpt is from the Java 21 command-line run.

No screenshot files were captured; this folder is included for the requested screenshots, and the genuine command outputs below provide the workflow evidence.

## Existing repository and remote

```text
$ git branch --show-current
main

$ git remote -v
origin  https://github.com/Rahul05102005/HCL-Training.git (fetch)
origin  https://github.com/Rahul05102005/HCL-Training.git (push)
```

## Feature branch and merge

```text
$ git switch -c feature/student-search
Switched to a new branch 'feature/student-search'

$ git commit -m "Add student lookup by ID"
[feature/student-search 83a2032] Add student lookup by ID
 1 file changed, 12 insertions(+), 1 deletion(-)

$ git switch main
Switched to branch 'main'

$ git merge --no-ff feature/student-search -m "Merge student search feature"
Merge made by the 'ort' strategy.
 .../src/main/java/com/hcl/student/Main.java | 13 ++++++++++++-
```

## Real conflict and resolution

```text
$ git merge --no-ff conflict/menu-details -m "Merge menu title update"
Auto-merging Assignment/Assignment 2/StudentRecordApp/src/main/java/com/hcl/student/Main.java
CONFLICT (content): Merge conflict in Assignment/Assignment 2/StudentRecordApp/src/main/java/com/hcl/student/Main.java
Automatic merge failed; fix conflicts and then commit the result.

$ git commit -m "Resolve student menu title conflict"
[main 63230b6] Resolve student menu title conflict
```

## Commit graph

This implementation-history snapshot was captured before the workflow documentation commit.

```text
* cd76db8 (HEAD -> main) Validate student IDs and marks
* 5bbbb46 Finalize Java 21 app and ignore build cache
* b6a77d5 Fix resolved menu formatting
*   63230b6 Resolve student menu title conflict
|\
| * 7268dc2 (conflict/menu-details) Update menu title on conflict branch
* | 65041b4 Update menu title on main
|/
*   b45da2a Merge student search feature
|\
| * 83a2032 (feature/student-search) Add student lookup by ID
|/
* 5aa442e Add student record app foundation
* 740f99f (origin/main, origin/HEAD) Preserve Assignment directory structure
```

## Java build and application run

Java is OpenJDK 21.0.6. Maven 3.9.6 built the project successfully:

```text
$ mvn -f "Assignment/Assignment 2/StudentRecordApp/pom.xml" clean package
[INFO] Compiling 2 source files with javac [debug release 21] to target\classes
[INFO] Building jar: ...\target\student-record-app-1.0-SNAPSHOT.jar
[INFO] BUILD SUCCESS
```

The Maven exec plugin was also used to launch the application with sample input. It added S101, searched for S101, and listed the record:

```text
Student added.
Enter student ID: ID: S101 | Name: Asha Rao | Marks: 92.5
Registered students:
ID: S101 | Name: Asha Rao | Marks: 92.5
Goodbye.
[INFO] BUILD SUCCESS
MAVEN_RUN_EXIT=0
```

## GitHub synchronization

The existing `origin` was reused. Fetch completed successfully and the comparison showed the remote was behind local `main`:

```text
$ git fetch origin
(completed successfully; no output)

$ git rev-list --left-right --count origin/main...main
0       9

$ git log -1 --oneline origin/main
740f99f Preserve Assignment directory structure
```

The existing branch was published, then a pull check confirmed the local branch matched GitHub:

```text
$ git push origin main
To https://github.com/Rahul05102005/HCL-Training.git
   740f99f..19ec188  main -> main

$ git pull --ff-only origin main
From https://github.com/Rahul05102005/HCL-Training
 * branch            main       -> FETCH_HEAD
Already up to date.
```
