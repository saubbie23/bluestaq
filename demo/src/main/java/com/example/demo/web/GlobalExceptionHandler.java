package com.example.demo.web;

import com.example.demo.dto.ApiResponse;
import com.example.demo.exception.NoteNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Translates exceptions into {@link ApiResponse} bodies with the matching
 * HTTP status. Every branch logs the request path and resolved status.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    static final String INTERNAL_ERROR_MESSAGE = "An unexpected error occurred";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleBodyValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField())
                .distinct()
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields, request, ex);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse> handleMethodValidation(
            HandlerMethodValidationException ex, HttpServletRequest request) {
        List<String> fields = ex.getParameterValidationResults().stream()
                .map(r -> r.getMethodParameter().getParameterName())
                .filter(n -> n != null)
                .distinct()
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields, request, ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<String> fields = ex.getConstraintViolations().stream()
                .map(v -> {
                    String path = v.getPropertyPath().toString();
                    return path.substring(path.lastIndexOf('.') + 1);
                })
                .distinct()
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields, request, ex);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter '" + ex.getName() + "'",
                null, request, ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleUnreadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request body", null, request, ex);
    }

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<ApiResponse> handleNotFound(
            NoteNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Note not found", null, request, ex);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse> handleConflict(
            OptimisticLockingFailureException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT,
                "The note was modified concurrently; please retry", null, request, ex);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "HTTP method not supported", null, request, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_MESSAGE, null, request, ex);
    }

    private ResponseEntity<ApiResponse> build(HttpStatus status, String message,
            List<String> invalidFields, HttpServletRequest request, Exception ex) {
        if (status.is5xxServerError()) {
            log.error("Request failed: path={} status={}", request.getRequestURI(), status.value(), ex);
        } else {
            log.warn("Request failed: path={} status={} reason={}",
                    request.getRequestURI(), status.value(), ex.getClass().getSimpleName());
        }
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("message", message);
        if (invalidFields != null) {
            error.put("invalidFields", invalidFields);
        }
        ApiResponse body = ApiResponse.builder()
                .endPoint(request.getMethod() + " " + request.getRequestURI())
                .code(String.valueOf(status.value()))
                .errorContent(error)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
