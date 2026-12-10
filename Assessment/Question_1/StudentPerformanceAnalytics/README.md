# Student Performance Analytics and Management System

Use JDK 21. In PowerShell, run these commands from this directory.

```powershell
javac --release 21 -d out src/Student.java src/StudentManagement.java src/PerformanceAnalytics.java src/Main.java
java -cp out Main
java -cp out Main 999
```

The default run searches for student 4. Pass an integer ID to search for another student. ID 999 demonstrates a missing record.

The application loads 10 students across three departments. Each subject is scored out of 100. The total is the sum of the subject marks, and the percentage is their mean. The overall and department averages give each subject mark equal weight. The highest scorer is selected by percentage, and the ranking uses descending total marks. A student at exactly 75% is excluded from the above-75% results.

Department reports run asynchronously through `CompletableFuture` against an immutable snapshot. Each report includes the student count, average mark, number above 75%, and top scorer.
