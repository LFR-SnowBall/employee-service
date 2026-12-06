package com.example.desarrollador.java.senior.exam.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.DATE_PATTERN;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final String FIELD_ERROR_FORMAT = "%s: %s";
    private static final String ERROR_SEPARATOR = "; ";
    private static final String REQUIRED_PARAMETER_ERROR = "Required parameter '%s' is missing";
    private static final String INVALID_PARAMETER_ERROR = "Invalid value for parameter '%s'";
    private static final String MALFORMED_JSON_ERROR = "Malformed JSON request";
    private static final String INVALID_DATE_ERROR = "Invalid value for field '%s': expected format %s";
    private static final String INVALID_FIELD_VALUE_ERROR = "Invalid value for field '%s'";
    private static final String UNEXPECTED_ERROR = "Unexpected error";

    @Override
    @NonNull
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            @NonNull MethodArgumentNotValidException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatus status,
            @NonNull WebRequest request) {

        String message = Stream.concat(
                        ex.getBindingResult().getFieldErrors().stream()
                                .sorted(Comparator.comparing(FieldError::getField))
                                .map(error -> String.format(FIELD_ERROR_FORMAT, error.getField(), error.getDefaultMessage())),
                        ex.getBindingResult().getGlobalErrors().stream()
                                .map(DefaultMessageSourceResolvable::getDefaultMessage))
                .collect(Collectors.joining(ERROR_SEPARATOR));

        return handleExceptionInternal(ex, message, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    @NonNull
    protected ResponseEntity<Object> handleExceptionInternal(
            @NonNull Exception ex,
            @Nullable Object body,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatus status,
            @NonNull WebRequest request) {

        if (status.is5xxServerError()) {
            log.error("Request failed with status {}", status.value(), ex);
        }

        return super.handleExceptionInternal(
                ex,
                ErrorResponse.of(status, resolveMessage(ex, status, body), path(request)),
                headers,
                status,
                request);
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFound(
            EmployeeNotFoundException ex, WebRequest request) {
        return respond(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException ex, WebRequest request) {
        String message = ex.getReason() != null ? ex.getReason() : ex.getStatus().getReasonPhrase();
        return respond(ex.getStatus(), message, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, WebRequest request) {
        log.error(UNEXPECTED_ERROR, ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR, request);
    }

    private ResponseEntity<ErrorResponse> respond(HttpStatus status, String message, WebRequest request) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message, path(request)));
    }

    private String resolveMessage(Exception ex, HttpStatus status, Object body) {
        if (body instanceof String text && !text.isBlank()) {
            return text;
        }
        if (ex instanceof MissingServletRequestParameterException missing) {
            return String.format(REQUIRED_PARAMETER_ERROR, missing.getParameterName());
        }
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            return String.format(INVALID_PARAMETER_ERROR, mismatch.getName());
        }
        if (ex instanceof HttpMessageNotReadableException unreadable) {
            return unreadableBodyMessage(unreadable);
        }
        return status.is5xxServerError() ? UNEXPECTED_ERROR : status.getReasonPhrase();
    }

    private String unreadableBodyMessage(HttpMessageNotReadableException ex) {
        InvalidFormatException invalid = invalidFormat(ex);
        if (invalid == null) {
            return MALFORMED_JSON_ERROR;
        }
        String field = invalid.getPath().stream()
                .map(reference -> reference.getFieldName() != null
                        ? reference.getFieldName()
                        : "[" + reference.getIndex() + "]")
                .collect(Collectors.joining("."));
        if (LocalDate.class.equals(invalid.getTargetType())) {
            return String.format(INVALID_DATE_ERROR, field, DATE_PATTERN);
        }
        return String.format(INVALID_FIELD_VALUE_ERROR, field);
    }

    private InvalidFormatException invalidFormat(Throwable cause) {
        while (cause != null) {
            if (cause instanceof InvalidFormatException invalid) {
                return invalid;
            }
            cause = cause.getCause();
        }
        return null;
    }

    private String path(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : "";
    }
}