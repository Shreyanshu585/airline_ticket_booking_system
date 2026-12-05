package com.shree.execption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * This service had no @RestControllerAdvice, so its business-rule checks -
 * code already exist, seating capacity cannot exceed total seats, this aircraft does not belong to your airline
 * (see the Service/Impl classes) - all fell through to Spring Boot's
 * default error handler, which omits the real exception message unless
 * server.error.include-message=always is set. The frontend only ever saw
 * a generic 500 with "message": "No message available".
 *
 * This catches the intentional cases - the exact types
 * `java.lang.Exception` and `java.lang.RuntimeException`, which is the
 * pattern used throughout this codebase for business-rule signals - and
 * returns their real message with a sensible HTTP status. Anything
 * unexpected (a real bug: NullPointerException, a JPA/DB exception, etc.)
 * is logged in full server-side but still reported to the client as a
 * generic message, so unexpected failures don't leak internal detail
 * while intentional ones are no longer silently swallowed.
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

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        // Thrown by @PreAuthorize when the caller's role doesn't match.
        // Without this, it would fall into the generic Exception handler
        // below, get treated as an unexpected bug (since its exact class
        // isn't Exception/RuntimeException), and come back as an opaque
        // 500 instead of a clear 403.
        return body(HttpStatus.FORBIDDEN, "You don't have permission to do that.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Unhandled exception in airline-core-service", ex);

        boolean isIntentionalBusinessException =
                (ex.getClass().equals(Exception.class) || ex.getClass().equals(RuntimeException.class))
                        && ex.getMessage() != null;

        if (isIntentionalBusinessException) {
            return body(statusFor(ex.getMessage()), ex.getMessage());
        }
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private HttpStatus statusFor(String message) {
        String m = message.toLowerCase();
        if (m.contains("not found") || m.contains("not set") || m.contains("not configured")) return HttpStatus.NOT_FOUND;
        if (m.contains("already") || m.contains("expired") || m.contains("does not belong")) return HttpStatus.CONFLICT;
        if (m.contains("invalid")) return HttpStatus.BAD_REQUEST;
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
