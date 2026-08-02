package com.example.employeeapi.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * Standardized error response body returned by {@link GlobalExceptionHandler}.
 *
 * <p>JSON shape: {@code {timestamp, status, error, message, fieldErrors?}}.
 * The {@code fieldErrors} property is omitted from the JSON output when {@code null}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<FieldError> fieldErrors
) {

    public ApiError(int status, String error, String message) {
        this(Instant.now(), status, error, message, null);
    }

    public ApiError(int status, String error, String message, List<FieldError> fieldErrors) {
        this(Instant.now(), status, error, message, fieldErrors);
    }

    /**
     * Field-level validation error details, populated for 400 responses triggered by
     * {@code MethodArgumentNotValidException} (i.e. {@code @Valid} failures on request bodies).
     */
    public record FieldError(String field, String message) {
    }
}
