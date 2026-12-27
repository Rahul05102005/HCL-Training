# Test cases

The successful `mvn clean verify` run on 2026-12-27 recorded 17 tests, 0 failures, 0 errors, and 0 skipped in Maven Surefire. Each scenario below passed; six grade boundary values are executed by the parameterized test. Captured Surefire XML and text reports are in `reports/surefire/`.

| ID | Test scenario | Input | Expected result | Actual result | Status |
| --- | --- | --- | --- | --- | --- |
| G-01 | Lowest valid mark | 0 | Grade F, failed | Match | Pass |
| G-02 | Highest failing mark | 49 | Grade F, failed | Match | Pass |
| G-03 | Pass threshold | 50 | Grade C, passed | Match | Pass |
| G-04 | Top of C band | 74 | Grade C, passed | Match | Pass |
| G-05 | Start of B band | 75 | Grade B, passed | Match | Pass |
| G-06 | Highest valid mark | 100 | Grade A, passed | Match | Pass |
| G-07 | Negative mark | -1 | IllegalArgumentException | Match | Pass |
| G-08 | Above maximum mark | 101 | IllegalArgumentException | Match | Pass |
| S-01 | Find existing student | ID 7 | Student returned and repository queried | Match | Pass |
| S-02 | Find missing student | ID 99 | StudentNotFoundException | Match | Pass |
| S-03 | Save student | Rahul, 88 | Trimmed name, grade B, repository save called | Match | Pass |
| W-01 | Valid grade API request | GET `/api/grades/90` | HTTP 200 and grade A JSON | Match | Pass |
| W-02 | Invalid grade API request | GET `/api/grades/101` | HTTP 400 and error JSON | Match | Pass |
| W-03 | Invalid student request | POST marks 101 | HTTP 400 validation error | Match | Pass |
| W-04 | Valid student request | POST Mina, 78 | HTTP 201 with student JSON | Match | Pass |
