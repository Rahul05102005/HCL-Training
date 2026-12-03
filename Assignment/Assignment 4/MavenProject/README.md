# Assignment 4 Maven Project

This Java 21 Maven project demonstrates a student marks average, a JUnit 5 unit test, an average-calculation debugging example, and an intentional `NullPointerException` for stack-trace analysis.

## Build and run

From this folder, run:

```sh
mvn "-Dmaven.repo.local=.maven-repository" clean compile
mvn "-Dmaven.repo.local=.maven-repository" test
mvn "-Dmaven.repo.local=.maven-repository" package
mvn "-Dmaven.repo.local=.maven-repository" -Dexec.mainClass="com.hcl.assignment4.GradeCalculatorApp" exec:java
```

The project-local cache avoids a workspace-specific permission issue with Maven's default cache path. It is ignored by Git.

The Maven reports and actual command output are in the parent `output/` and `documentation/` folders.
