package com.queueless.common.exception;

import java.time.Instant;
import java.util.Map;

public record ApiError(

        boolean success,

        int status,

        String errorCode,

        String message,

        String path,

        Instant timestamp,

        Map<String, String> fieldErrors

) {

    public ApiError {
        fieldErrors = Map.copyOf(fieldErrors);
    }

    public static ApiError of(
            ErrorCode errorCode,
            String message,
            String path) {

        return of(
                errorCode,
                message,
                path,
                Map.of()
        );
    }

    public static ApiError of(
            ErrorCode errorCode,
            String message,
            String path,
            Map<String, String> fieldErrors) {

        return new ApiError(
                false,
                errorCode.getStatus().value(),
                errorCode.name(),
                message,
                path,
                Instant.now(),
                fieldErrors
        );
    }
}
