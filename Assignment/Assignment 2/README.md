# Assignment 2 – Modern Java (8–21)

## Objective
Use Java streams, `Optional`, text blocks, and switch expressions to summarize student results and create a performance report.

## Features implemented
- Stream operations calculate the number of passed students, the highest mark, and the average mark.
- `Optional<Student>` safely demonstrates both a found and a missing student search.
- A Java text block creates a formatted student performance table.
- A switch expression assigns grades using the required mark ranges.

## Technologies used
Java 21 and standard Java APIs. No external libraries are needed.

## Project structure

```text
Assignment 2/
├── src/
│   └── Main.java
├── output/
│   └── sample-output.txt
├── screenshots/                 # Existing screenshots retained unchanged
├── README.md
└── EXPLANATION.md
```

## How the program works
The program creates ten student records, calculates class results with streams, performs one successful and one unsuccessful ID search, then prints a table containing each student's marks and grade. Grade ranges are A (90–100), B (80–89), C (70–79), D (60–69), E (50–59), and F (below 50).

## Run
From the `Assignment 2` folder, compile and run:

```sh
mkdir out
javac --release 21 -d out src/Main.java
java -cp out Main
```

The saved example run is in `output/sample-output.txt`. The screenshots folder was retained from the earlier version as requested.
