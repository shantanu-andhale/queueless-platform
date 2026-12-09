package com.queueless.common.exception;

import java.util.Objects;

public class QueueLessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;

    public QueueLessException(
            ErrorCode errorCode,
            String message) {

        super(message);

        this.errorCode = Objects.requireNonNull(errorCode);
    }

    public QueueLessException(
            ErrorCode errorCode,
            String message,
            Throwable cause) {

        super(message, cause);

        this.errorCode = Objects.requireNonNull(errorCode);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
