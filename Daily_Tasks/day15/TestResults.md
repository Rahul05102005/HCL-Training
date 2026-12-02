# Day 15 Test Results

| Test case | Expected result | Actual result | Status |
|---|---|---|---|
| Compile Day 15 application | Compiles with configured JDK 21 | `javac 21.0.6` completed with exit code 0 | PASS |
| Run console demonstration | Displays subscription, Optional, and date/time examples | Java process completed with exit code 0 | PASS |
| Optional methods | Examples cover `of`, both `ofNullable` cases, `empty`, `map`, successful `flatMap`, defaults, `orElseThrow`, presence, and filtering | Output showed map value `4`, null Optional absent, `Meera` present, successful `MEERA` transform, eager fallback count 1 and lazy fallback count unchanged, filter output, and custom missing-subscription message | PASS |
| Expiry and grace dates | Expiry is start plus one year; grace ends seven days after expiry | Start `15 Jan 2026`, expiry `15 Jan 2027`, grace end `22 Jan 2027`, remaining `44` days on `02 Dec 2026` | PASS |
| Subscription status boundaries | Before start not started; start and expiry dates active; following seven days in grace; next day expired | Built-in assertions checked all five boundary points; output `Status boundary checks: passed` | PASS |
| Date/time formatting and calculations | Readable formatted values; correct Period, Duration, and UTC-to-IST examples | `P1Y`; meeting duration 2h30m; `09:00Z` became `14:30+05:30[Asia/Kolkata]` | PASS |
| Tournament production source compilation | Current Java sources compile | Direct `javac` compilation completed with exit code 0 | PASS |
| Tournament Optional and date usage | Existing lookup and date implementation matches review notes | Source inspection confirmed Optional lookup and java.time usage; no legacy date APIs found | PASS |
| Existing tournament Maven tests | Existing relevant tests pass | `mvn -o "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository" test` completed: 9 tests, 0 failures, 0 errors, 0 skipped. The default Maven repository path was inaccessible, so the command used the existing user cache. | PASS |
