# Explanation: Functional Interfaces

This program stores information about ten students. Each student has an ID, a name, and marks. The `Student` record is a compact way to keep these three related values together. A `List<Student>` holds the sample records so the program can process them one by one.

The assignment demonstrates three functional interfaces from `java.util.function`:

- `Predicate<Student>` answers a yes-or-no question. The predicate checks whether a student's marks are at least 50. Its `test` method returns `true` for a passing student and `false` otherwise.
- `Function<Student, String>` takes one student and returns a formatted line of text. The program uses its `apply` method to create the display text.
- `Consumer<String>` accepts a value and performs an action without returning anything. Here, `System.out::println` is used as the consumer to print each formatted line.

In `main`, a for-each loop visits the collection. The predicate is tested for each student. When it returns `true`, the program passes that student's formatted information to the printer. Students with marks below 50 are not printed. This makes each step clear: check, convert, and display.

The lambda expressions provide the behavior for the predicate and function. The method reference `System.out::println` provides the consumer. These are concise ways to supply behavior to a functional interface. The program uses a regular loop rather than the Stream API, keeping this assignment focused on predicates, functions, and consumers. The same students are used in Assignment 2, where streams and other modern Java features are demonstrated separately.
