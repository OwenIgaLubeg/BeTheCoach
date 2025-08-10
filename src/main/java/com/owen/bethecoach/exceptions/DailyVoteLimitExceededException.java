package com.owen.bethecoach.exceptions;

public class DailyVoteLimitExceededException extends RuntimeException {
    public DailyVoteLimitExceededException(String message) {
        super(message);
    }

    public DailyVoteLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }
} 