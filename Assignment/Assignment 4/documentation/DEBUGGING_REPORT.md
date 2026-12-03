# Debugging Report

## Problem and intentional defect

`GradeCalculator.calculateAverage` sums marks into an `int`, then divides by the array length. The initial version used:

```java
double average = totalMarks / marks.length;
```

Both operands are integers, so Java performs integer division before converting the result to `double`.

## Incorrect output

For marks `[80, 90, 75]`, the total is 245 and there are 3 marks. The initial run displayed:

```text
Student marks: [80, 90, 75]
Average marks: 81.00
```

The expected average is 245 / 3 = 81.666..., displayed as `81.67`. The captured run is `output/debug-before-fix.txt`.

## Debugger session and inspected values

The VS Code debugger UI could not be reached through the available computer-use connection. I used the installed JDB command-line debugger instead; the session output is saved in `output/debugger-session.txt`. No VS Code session is claimed.

The breakpoint was set at `GradeCalculator.java:21`, on the average calculation. At that point JDB showed:

| Variable | Value |
| --- | ---: |
| `marks[0]` | 80 |
| `marks[1]` | 90 |
| `marks[2]` | 75 |
| `totalMarks` | 245 |
| `marks.length` | 3 |
| `average` after stepping over the line | 81.0 |

For a VS Code walkthrough, open `GradeCalculatorApp.main`, set a breakpoint at the calculation line in `GradeCalculator.java`, and inspect `marks`, `totalMarks`, and `average` in Variables. The relevant locations are line 21 (calculation), line 22 (return), and line 9 of `GradeCalculatorApp.java` (call site).

## Reason and correction

The defect is integer division: `245 / 3` evaluates to `81`, and only then is `81` assigned to a `double`. I changed the expression to cast the total before dividing:

```java
double average = (double) totalMarks / marks.length;
```

## Correct output

After the correction, the output was:

```text
Student marks: [80, 90, 75]
Average marks: 81.67
```

The corrected direct run is in `output/debug-after-fix.txt`; the Maven run is in `output/run-after-fix.txt`. The unit test also verifies the fractional average.
