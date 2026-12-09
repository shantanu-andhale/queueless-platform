package com.queueless.common.exception;

public class EmailAlreadyExistsException
        extends QueueLessException {

    private static final long serialVersionUID = 1L;

    public EmailAlreadyExistsException() {

        super(
                ErrorCode.EMAIL_ALREADY_EXISTS,
                "An account with this email already exists"
        );
    }

    public EmailAlreadyExistsException(Throwable cause) {

        super(
                ErrorCode.EMAIL_ALREADY_EXISTS,
                "An account with this email already exists",
                cause
        );
    }
}
