package com.shree.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * There was no @RestControllerAdvice anywhere in this service, so every
 * exception - including the plain `throw new Exception("email already
 * registered")` / `throw new Exception("invalid password")` business
 * checks in AuthServiceImpl - fell through to Spring Boot's default error
 * handler. That handler omits the real message unless
 * server.error.include-message=always is set, so the client only ever saw
 * a generic 500 with "message": "No message available", regardless of
 * what actually went wrong.
 *
 * Fix: catch it here and return the real message with a sensible status
 * code, but only for exceptions this codebase throws intentionally as a
 * business-rule signal - the exact type `java.lang.Exception`, which is
 * the pattern AuthServiceImpl uses throughout. Anything else (a real bug -
 * NullPointerException, a DB failure, etc.) is logged in full server-side
 * and still reported to the client as a generic message, so unexpected
 * failures don't leak internal detail while intentional ones are no
 * longer silently swallowed.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map((FieldError fe) -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(" "));
        return body(HttpStatus.BAD_REQUEST, message.isBlank() ? "Validation failed." : message);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UsernameNotFoundException ex) {
        return body(HttpStatus.UNAUTHORIZED, "No account matches that email and password.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        // Thrown by @PreAuthorize (e.g. GET /api/users requiring
        // ROLE_SYSTEM_ADMIN) when the caller's role doesn't match. Without
        // this it would fall into handleGeneric below and come back as an
        // opaque 500 instead of a clear 403.
        return body(HttpStatus.FORBIDDEN, "You don't have permission to do that.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Unhandled exception in user-service", ex);

        boolean isIntentionalBusinessException = ex.getClass().equals(Exception.class) && ex.getMessage() != null;
        if (isIntentionalBusinessException) {
            return body(statusFor(ex.getMessage()), ex.getMessage());
        }
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private HttpStatus statusFor(String message) {
        String m = message.toLowerCase();
        if (m.contains("already registered") || m.contains("already exists")) return HttpStatus.CONFLICT;
        if (m.contains("invalid password") || m.contains("not found")) return HttpStatus.UNAUTHORIZED;
        return HttpStatus.BAD_REQUEST;
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("timestamp", Instant.now().toString());
        payload.put("status", status.value());
        payload.put("error", status.getReasonPhrase());
        payload.put("message", message);
        return ResponseEntity.status(status).body(payload);
    }
}
