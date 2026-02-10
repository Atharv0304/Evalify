package com.exam.online.exception;

/**
 * UnauthorizedException - Thrown when user is not authorized for an operation
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
