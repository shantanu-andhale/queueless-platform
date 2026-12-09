package com.queueless.common.exception;

public class ResourceConflictException
        extends QueueLessException {

    private static final long serialVersionUID = 1L;

    public ResourceConflictException(String message) {

        super(
                ErrorCode.RESOURCE_CONFLICT,
                message
        );
    }

    public ResourceConflictException(
            String message,
            Throwable cause) {

        super(
                ErrorCode.RESOURCE_CONFLICT,
                message,
                cause
        );
    }
}
