# Explanation: Modern Java Features

This program reuses the ten student records from Assignment 1 and focuses on modern Java features. A `Student` record keeps each student's ID, name, and marks together. The list is the source data for the summaries, searches, and report.

## Stream API
The Stream API lets the program process a collection in steps. The first stream filters students whose marks are 50 or higher and counts them. A second stream maps each student to an integer mark, then finds the maximum. A third stream calculates the average. `orElse` supplies a safe fallback value if the list is empty, so the summary methods still have a defined result.

## Optional searches
The search method returns `Optional<Student>`. An `Optional` represents a value that might or might not be present. `findFirst()` returns an optional result rather than `null`. The program searches for ID 1006, which exists, and ID 9999, which does not. `ifPresentOrElse()` prints the student when found and a not-found message otherwise. Both outcomes are handled without dereferencing a missing value or causing a `NullPointerException`.

## Switch expression for grades
The `gradeFor` method uses a switch expression to return a grade. Dividing the integer mark by ten groups marks into ranges: 90–100 maps to 9 or 10, 80–89 to 8, and so on. The cases return A through E, while the default gives F for marks below 50.

## Text block report
A text block uses triple quotes to write multiple lines in a readable form. The report method uses a text block for the table heading and borders, then adds one formatted row for each student. This keeps the report layout understandable in the source code while producing aligned columns in the output.

The program runs from one `Main.java` file and uses only Java's standard library. Assignment 1 covers `Predicate`, `Function`, and `Consumer`; those demonstrations are kept separate from this assignment's streams, optional searches, report, and grading logic.
