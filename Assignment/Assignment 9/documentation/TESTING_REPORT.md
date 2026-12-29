# Testing report

## Test scenarios

The full-context MockMvc suite checks application startup; student create, list, read, update, and delete; missing-student and validation responses; correlation ID generation, acceptance, response propagation, and cleanup; absence of submitted sentinel values from captured application logs; and the exposed health, info, and metrics endpoints.

## Actual results

`mvn clean verify` completed successfully on 2026-12-29. Surefire recorded **8 tests, 0 failures, 0 errors, and 0 skipped**. The scenarios above passed, including the assertion that test password, token, and private-name sentinel values do not appear in captured application logs. See `reports/test-summary.txt` for the summary, `reports/surefire/` for the generated Surefire XML and text files, and `reports/application.log` for actual log lines from the successful run. The captured log file was checked for those sentinel values before it was copied.

## Issues found and corrections

The first run exposed a test-only numeric conversion assumption: JSONPath returned the student ID as an `Integer`, while the test cast it directly to `Long`. The test now reads it as `Number` and calls `longValue()`. The rerun passed all 8 tests. No application defect remained from that issue.
