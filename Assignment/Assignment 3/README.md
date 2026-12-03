# Assignment 3: Git Fundamentals and Collaboration

## Objective

Build a simple Java 21 student record application and demonstrate Git branches, commits, merges, merge conflict resolution, and synchronization with the existing GitHub repository.

## Project description

`StudentRecordApp` is a beginner-friendly Maven console project. It stores student IDs, names, and marks in memory while the application is running.

## Features

- Add a student, with duplicate ID and marks validation.
- Display all student records.
- Search for a student by ID.
- Show the total number of saved student records.
- Exit through a simple text menu.

## Technologies

- Java 21
- Apache Maven
- Git and the existing HCL-Training GitHub repository

## Run the application

Open a terminal in `StudentRecordApp` and run:

```sh
mvn clean package
mvn exec:java -Dexec.mainClass="com.hcl.studentrecords.StudentRecordApp"
```

If the Maven Exec plugin is unavailable, compile and run with the JDK directly:

```sh
javac --release 21 -d target/classes src/main/java/com/hcl/studentrecords/*.java
java -cp target/classes com.hcl.studentrecords.StudentRecordApp
```

The application stores records in memory; they are cleared when it exits.

## Documentation and evidence

Workflow details and actual command output are in `documentation/`. The `screenshots/` folder is reserved for screenshots; terminal evidence is recorded in the documentation when screenshots are unavailable.
