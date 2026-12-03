# Day 17 Test Results

| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Compile application | Java 21 source compiles | `javac` exit code 0 | PASS |
| Record creation, accessors, equality, hash, toString | Generated value behavior works | Printed record/accessor; equality and hash comparison true | PASS |
| Shape calculations | Correct areas for all variants | Circle 12.57, rectangle 12.00, triangle 5.00 | PASS |
| Compact constructor validation | Invalid dimensions rejected | Circle radius 0 rejected with expected message | PASS |
| Sealed exhaustive switch and switch expression | Each permitted shape and sample switch arm handled | Program compiled and printed correct results | PASS |
| Pattern matching | Correct Circle binding | Matched radius 3.0 | PASS |
| Text block invoice | Formatted customer, invoice, amount, payment | All four fields printed in readable multiline output | PASS |
| `var` example | Local inference compiles and runs | Inferred String label printed | PASS |
| Immutable collections | List/Set/Map creation succeeds; mutation rejected | All created; `List.add` raised caught `UnsupportedOperationException` | PASS |
| String methods | Cleaning and line/string operations work | strip, isBlank, lines, repeat displayed expected values | PASS |
| Existing project tests | No unexpected failures after refactoring | `mvn -o "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" test`: 9 tests, 0 failures, 0 errors, 0 skipped | PASS |
