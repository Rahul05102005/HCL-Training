# Secure logging

## Never put these values in application logs

- Passwords or password reset values.
- JWT access or refresh tokens.
- Authorization and cookie headers.
- API keys, signing secrets, or database credentials.
- Full request bodies and unnecessary personal information.

The student API logs operation types and generated IDs, but not names or courses. Validation messages include the field name only and do not include the rejected value. Unexpected exceptions are returned to callers as a generic 500 response; the log records an error event and correlation ID without printing the exception or submitted data.

## Insecure and corrected examples

**Insecure:**

```java
LOGGER.info("Login attempt user={} password={} token={}", username, password, accessToken);
LOGGER.error("Request failed body={} headers={}", requestBody, headers, exception);
```

**Corrected:**

```java
LOGGER.warn("User authentication failed");
LOGGER.error("Unexpected request failure correlationId={}", correlationId);
```

Keep secrets out of message arguments, exception messages, and MDC values. Do not pass a raw exception to the logger if its message could contain request data.

## Review checklist

- Search log statements for `password`, `token`, `authorization`, `secret`, and request-body variables.
- Confirm log messages do not contain submitted names, emails, or other personal fields unless a documented need exists.
- Use parameterized SLF4J messages and safe identifiers.
- Return generic error details to the caller for unexpected failures.
- Check generated log samples before sharing or committing them.
