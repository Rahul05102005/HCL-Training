# Day 17: Java 9–21 Features and Modern APIs

## Objective

Practice modern Java language features and library methods with a runnable Java 21 lab.

## Lab and concepts

`ModernJavaLab` demonstrates records and generated record behavior, compact-constructor validation, a sealed `Shape` interface with permitted shape records, an exhaustive pattern-matching switch, switch expressions, `instanceof` pattern matching, text blocks, `var`, immutable `List.of`/`Set.of`/`Map.of` collections, and modern String methods.

Circle, Rectangle, and Triangle reject non-positive dimensions and calculate areas. The invoice text block is formatted with a customer name, invoice number, amount, and payment instructions. Immutable collection modification is caught and reported.

## Compile and run

From the repository root in PowerShell with JDK 21:

```powershell
$out = 'Daily_Tasks/day17/output'
javac -encoding UTF-8 -d $out Daily_Tasks/day17/src/main/java/modernjava/ModernJavaLab.java
java -cp $out modernjava.ModernJavaLab
```

The run output is captured in `output/run-output.txt`. Java 21 supports finalized pattern matching for switch and records; no preview flags are used. See `ModernJavaNotes.md` for feature versions and guidance.

## Existing project review

The project already uses Java 21, records, sealed `MatchResult` types, switch pattern matching in tests, text blocks, immutable factory collections, and `var` in suitable local code. No conversion was warranted; domain objects are mutable and have identity/lifecycle behavior. Details are in `ProjectModernizationReview.md`.

## Verification and conclusion

Compilation and execution passed on JDK 21. Results and concrete output are recorded in `TestResults.md` and `output/run-output.txt`. The lab shows how modern syntax can make small immutable models and value transformations clearer.
