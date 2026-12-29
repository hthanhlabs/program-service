package com.thanhnguyen.programservice.exception;

import com.thanhnguyen.programservice.dto.response.ApiErrorResponse;
import com.thanhnguyen.programservice.exception.ProgramExceptions.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return buildError(HttpStatus.BAD_REQUEST, "PROGRAM_VALIDATION_FAILED",
                "Request validation failed", request, errors);
    }

    @ExceptionHandler(DuplicateProgramCodeException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicate(
            DuplicateProgramCodeException ex, HttpServletRequest request) {
        return buildError(HttpStatus.CONFLICT, "PROGRAM_DUPLICATE_CODE", ex.getMessage(), request, null);
    }

    @ExceptionHandler(ProgramNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ProgramNotFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, "PROGRAM_NOT_FOUND", ex.getMessage(), request, null);
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(
            org.springframework.dao.DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Unique constraint violated path={}", request.getRequestURI());
        return buildError(HttpStatus.CONFLICT, "PROGRAM_DUPLICATE_CODE", "Ma nganh da ton tai", request, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return buildError(HttpStatus.FORBIDDEN, "PROGRAM_ACCESS_DENIED", ex.getMessage(), request, null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleStatus(
            ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return buildError(status, "PROGRAM_REQUEST_ERROR", status.getReasonPhrase(), request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled error path={}", request.getRequestURI(), ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "PROGRAM_INTERNAL_ERROR",
                "Unexpected internal error", request, null);
    }

    private ResponseEntity<ApiErrorResponse> buildError(
            HttpStatus status, String code, String message, HttpServletRequest request,
            Map<String, String> fieldErrors) {
        if (status.is4xxClientError()) {
            log.warn("Request rejected status={} code={} path={}", status.value(), code, request.getRequestURI());
        }
        ApiErrorResponse body = ApiErrorResponse.of(
                status.value(), code, message, request.getRequestURI(),
                request.getHeader("X-Correlation-Id"), fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
