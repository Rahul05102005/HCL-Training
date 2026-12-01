# Explanation of Modern Java Features

This assignment uses a `Student` record to store a student's ID, name, and marks. A record is a compact Java data type: Java supplies accessors such as `student.name()` and makes its fields final, which suits data that should not change after creation.

## Functional interfaces
A functional interface has one abstract method, so a lambda expression can provide its behavior. `Predicate<Student>` checks a condition and returns `true` or `false`; here, it checks whether marks are at least 50. `Function<Student, String>` accepts a student and produces a formatted display string. `Consumer<String>` accepts a string and performs an action without returning a result; the program uses `System.out::println` to print each formatted student.

## Stream API
The Stream API processes a sequence of values through readable operations without requiring manual loop bookkeeping. `filter()` keeps only values matching a condition. `count()` returns how many values remain. `max()` finds the greatest element using a comparison rule, which this program bases on marks. `mapToInt()` converts students into integer marks, and `average()` calculates their mean as an `OptionalDouble`; `orElse(0.0)` supplies a safe fallback if there are no values. Streams make it easy to express the passed-student list and class summary as pipelines.

## Optional
`findFirst()` returns an `Optional<Student>` because a search may find a student or may find nothing. `ifPresentOrElse()` handles both outcomes explicitly. This avoids returning or using a null value and prevents a missing result from causing a `NullPointerException`.

## Text blocks and switch expressions
A text block uses triple quotes (`"""`) to write multi-line strings with natural line breaks. The report uses one for its table heading, making the layout easier to read in source code. A switch expression evaluates a value and returns a result. The `gradeFor` method uses it to map mark ranges to grades, with grouped cases for A and a default case for marks below 50. Since the sample marks are between 0 and 100, dividing by ten maps each mark to the intended grade range.
