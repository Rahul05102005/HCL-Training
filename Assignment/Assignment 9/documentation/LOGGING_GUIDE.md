# Logging guide

## SLF4J and Logback

SLF4J is the logging facade imported by application code. A facade keeps application classes independent of the logging backend. Spring Boot configures Logback as the backend, using `src/main/resources/logback-spring.xml` for console and size-and-time rolling file output.

The console appender remains active if file logging cannot open the log directory. The rolling file keeps at most seven days, rotates at 10 MB, and caps archives at 70 MB. Set `LOG_DIR` to choose another location. The default is `logs/assignment9.log`.

## Levels

| Level | Use in this project |
| --- | --- |
| TRACE | Fine-grained lookup and request completion details when enabled. |
| DEBUG | Request method flow and list count for development. |
| INFO | Application startup and student create, update, or delete events. |
| WARN | Invalid student requests and missing students; processing can continue. |
| ERROR | Unexpected server failures, with no request body or stack trace written to the application log. |

Default application logging is INFO, while Spring framework logs are WARN. To turn on detailed application messages for a demonstration, run `mvn spring-boot:run "-Dspring-boot.run.arguments=--logging.level.com.hcl.assignment9=TRACE"`.

## Meaningful message examples

```text
INFO  Student created id=12
WARN  Student request validation failed field=name
ERROR Unexpected request failure correlationId=review-123
```

Log messages describe the event and use IDs for support lookup. They do not print a request body or student name. The correlation ID is supplied by MDC and appended by the Logback pattern, so it is available to controller, service, and error-handler logs without passing it through every method.
