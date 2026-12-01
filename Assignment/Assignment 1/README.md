# Assignment 1 – Modern Java (8–21)

## Objective
Demonstrate modern Java features with a small student marks program, written for Java 21.

## Java version
Java 21 (the program uses records, text blocks, switch expressions, and Stream API features).

## Project structure

```text
Assignment1/
├── src/
│   └── Main.java
├── output/
│   └── sample-output.txt
├── README.md
└── EXPLANATION.md
```

## Run the program
Open a terminal in the `Assignment1` folder and run:

```sh
javac -d out src/Main.java
java -cp out Main
```

The generated class files are placed in `out/`. The example run is saved in `output/sample-output.txt`.

## Features implemented
- An immutable `Student` record and ten realistic student examples.
- `Predicate<Student>`, `Function<Student, String>`, and `Consumer<String>`.
- Stream pipelines for passed count, highest mark/student, and average mark.
- `Optional<Student>` searches for both a present and a missing ID.
- A text block performance report and a switch expression for grades.
- No external libraries or frameworks.
