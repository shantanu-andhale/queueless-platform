package com.queueless.common.exception;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.ErrorResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger =
	        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(QueueLessException.class)
    public ResponseEntity<ApiError> handleQueueLessException(
            QueueLessException exception,
            HttpServletRequest request) {

        ErrorCode errorCode = exception.getErrorCode();

        ApiError error = ApiError.of(
                errorCode,
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();

        for (FieldError fieldError :
                exception.getBindingResult().getFieldErrors()) {

            String field = fieldError.getField();

            String message = fieldError.getDefaultMessage();

            fieldErrors.merge(
                    field,
                    message != null ? message : "Invalid value",
                    (first, second) ->
                            first.compareTo(second) <= 0
                                    ? first : second
            );
        }

        ErrorCode errorCode = ErrorCode.VALIDATION_FAILED;

        ApiError error = ApiError.of(
                errorCode,
                "Request validation failed",
                request.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        ErrorCode errorCode = ErrorCode.MALFORMED_REQUEST;

        ApiError error = ApiError.of(
                errorCode,
                "Request body is missing, malformed or contains invalid data",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request) throws Exception {

        // Preserve Spring MVC and Spring Security error handling.
        if (exception instanceof ErrorResponse
                || exception instanceof AuthenticationException
                || exception instanceof AccessDeniedException) {

            throw exception;
        }

        // Record safe diagnostic information internally.
        logger.error(
                "Unexpected exception: type={}",
                exception.getClass().getName()
        );

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;

        // Return a safe, standardized response to the client.
        ApiError error = ApiError.of(
                errorCode,
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(error);
    }

}
