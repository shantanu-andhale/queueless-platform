package com.queueless.common.exception;

public class ResourceNotFoundException
        extends QueueLessException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {

        super(
                ErrorCode.RESOURCE_NOT_FOUND,
                message
        );
    }
}
