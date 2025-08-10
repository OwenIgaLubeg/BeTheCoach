package com.owen.bethecoach.exceptions;

public class InsufficientVotesException extends RuntimeException {
    public InsufficientVotesException(String message) {
        super(message);
    }

    public InsufficientVotesException(String message, Throwable cause) {
        super(message, cause);
    }
} 