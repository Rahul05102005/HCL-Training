# Stack-Trace Analysis

## Sample stack trace

`StackTraceDemo` calls `countNameCharacters(null)`. The method tries to call `length()` on the null reference. The actual JDK 21 output is saved in `output/stacktrace-output.txt`; the relevant trace is:

```text
Exception in thread "main" java.lang.NullPointerException: Cannot invoke "String.length()" because "studentName" is null
	at com.hcl.assignment4.StackTraceDemo.countNameCharacters(StackTraceDemo.java:10)
	at com.hcl.assignment4.StackTraceDemo.main(StackTraceDemo.java:6)
```

## Analysis

- **Exception type:** `java.lang.NullPointerException`.
- **Cause:** `studentName` is `null`, and the code invokes `studentName.length()`.
- **Class and method:** `StackTraceDemo.countNameCharacters`.
- **Responsible line:** `StackTraceDemo.java:10`.
- **Call site:** `StackTraceDemo.main`, line 6, passed the null value.

## What to check next

Start at the first application frame, line 10, then inspect `studentName`. Follow the next frame to line 6 to find where the value came from. Check whether a missing name is allowed and whether it should be rejected or replaced before use.

## Possible fix

Validate the argument before calling `length()`, for example:

```java
if (studentName == null) {
    throw new IllegalArgumentException("studentName cannot be null");
}
return studentName.length();
```

Alternatively, ensure the caller always supplies a non-null name. The demo intentionally remains exception-producing so the stack trace can be regenerated.
