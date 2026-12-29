# Request correlation IDs

## Purpose

A correlation ID connects the logs for one HTTP request. When a caller reports an issue, support can search using the response's `X-Correlation-ID` value without searching by a student's personal information.

## Request flow

1. `CorrelationIdFilter` reads `X-Correlation-ID`.
2. Values with 1–64 letters, digits, periods, underscores, or hyphens are accepted. Missing or unsafe values are replaced with a UUID.
3. The filter puts the ID in SLF4J MDC under `correlationId` and sets the same response header.
4. Controller, service, and exception logs include the MDC value through the Logback pattern.
5. A `finally` block removes the MDC value after request processing, including when request processing throws.

## MDC and sample output

MDC (Mapped Diagnostic Context) is a per-thread map of contextual values. Logback's `%X{correlationId:-none}` reads the request ID. A sample line looks like this:

```text
2026-12-29T10:15:30.123+05:30 INFO  [http-nio-8080-exec-1] [cid=demo-001] c.h.a.service.StudentService - Student created id=1
```

The `cid` value is the correlation ID. If a message is written outside an HTTP request, the pattern displays `none`.
