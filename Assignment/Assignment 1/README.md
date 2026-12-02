# Assignment 1 – Functional Interfaces

## Objective
Use Java functional interfaces to filter and display student records in a simple program.

## Features implemented
- A `Student` record containing an ID, name, and marks.
- A collection containing ten student records.
- A `Predicate<Student>` to select students with marks of 50 or above.
- A `Function<Student, String>` to format a student's details.
- A `Consumer<String>` to print the formatted details.

## Technologies used
Java 21 and the standard Java Collections and Functional Interface APIs. No external libraries are needed.

## Project structure

```text
Assignment 1/
├── src/
│   └── Main.java
├── output/
│   └── sample-output.txt
├── README.md
└── EXPLANATION.md
```

## How the program works
The program creates ten students in a list, checks each student with the predicate, formats students who passed with the function, and prints each formatted line with the consumer. Students with marks below 50 are skipped.

## Run
From the `Assignment 1` folder, compile and run:

```sh
mkdir out
javac --release 21 -d out src/Main.java
java -cp out Main
```
