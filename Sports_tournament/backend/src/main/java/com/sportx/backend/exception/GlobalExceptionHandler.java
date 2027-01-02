package com.sportx.backend.exception;

import com.sportx.core.exceptions.FixtureConflictException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(), request);
    }

    @ExceptionHandler(BadRequestException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleBadRequest(
            BadRequestException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleConflict(
            ConflictException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
    }

    @ExceptionHandler(FixtureConflictException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleFixtureConflict(
            FixtureConflictException ex, HttpServletRequest request) {
        var response = problem(HttpStatus.CONFLICT, "Fixture Scheduling Conflict", ex.getMessage(), request);
        if (ex.getConflictDetail() != null) {
            response.getBody().setProperty("details", List.of(ex.getConflictType() + ": " + ex.getConflictDetail()));
        }
        return response;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return problem(HttpStatus.UNAUTHORIZED, "Unauthorized", request.getRequestURI().matches(".*/auth/(refresh|logout)")
                ? "Invalid or expired refresh token" : "Invalid username or password", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "Forbidden", "You do not have permission to perform this action.", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .toList();
        var response = problem(HttpStatus.BAD_REQUEST, "Validation Failed",
                "The request contains invalid data.", request, details);
        response.getBody().setProperty("fieldErrors", ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage())).toList());
        return response;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        var response = problem(HttpStatus.BAD_REQUEST, "Validation Failed",
                "The request contains invalid data.", request);
        response.getBody().setProperty("fieldErrors", ex.getConstraintViolations().stream()
                .map(error -> new FieldError(error.getPropertyPath().toString(), error.getMessage())).toList());
        return response;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public org.springframework.http.ResponseEntity<ProblemDetail> handleMalformedRequest(
            Exception ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Bad Request",
                "The request contains invalid or malformed data.", request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported Media Type",
                "Send a supported request content type.", request);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, org.springframework.dao.OptimisticLockingFailureException.class})
    public org.springframework.http.ResponseEntity<ProblemDetail> handleDataConflict(
            org.springframework.dao.DataAccessException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Conflict",
                "The request conflicts with an existing record.", request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed",
                "This HTTP method is not supported for the requested resource.", request);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleNotAcceptable(
            HttpMediaTypeNotAcceptableException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_ACCEPTABLE, "Not Acceptable",
                "SportX returns JSON. Send an Accept header that allows application/json.", request);
    }

    @ExceptionHandler(Exception.class)
    public org.springframework.http.ResponseEntity<ProblemDetail> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled API exception type={}", ex.getClass().getSimpleName(),
                safeStackTrace(ex, new IdentityHashMap<>()));
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred. Please try again later.", request);
    }

    private org.springframework.http.ResponseEntity<ProblemDetail> problem(
            HttpStatus status, String title, String detail, HttpServletRequest request) {
        return problem(status, title, detail, request, null);
    }

    public record FieldError(String field, String message) {}

    /** Retains stack frames while removing potentially sensitive exception messages from logs. */
    private Throwable safeStackTrace(Throwable source, Map<Throwable, Throwable> copies) {
        Throwable existing = copies.get(source);
        if (existing != null) return existing;
        Throwable safe = new Exception(source.getClass().getSimpleName());
        copies.put(source, safe);
        safe.setStackTrace(source.getStackTrace());
        if (source.getCause() != null && source.getCause() != source) {
            safe.initCause(safeStackTrace(source.getCause(), copies));
        }
        for (Throwable suppressed : source.getSuppressed()) {
            safe.addSuppressed(safeStackTrace(suppressed, copies));
        }
        return safe;
    }

    private org.springframework.http.ResponseEntity<ProblemDetail> problem(
            HttpStatus status, String title, String detail, HttpServletRequest request, List<String> details) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setType(URI.create("about:blank"));
        body.setTitle(title);
        body.setInstance(URI.create(request.getRequestURI()));
        body.setProperty("message", detail);
        body.setProperty("timestamp", LocalDateTime.now().toString());
        if (details != null && !details.isEmpty()) {
            body.setProperty("details", details);
        }
        return org.springframework.http.ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }
}
