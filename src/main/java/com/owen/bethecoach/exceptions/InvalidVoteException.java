package com.owen.bethecoach.exceptions;

public class InvalidVoteException extends RuntimeException {
    public InvalidVoteException(String message) {
        super(message);
    }

    public InvalidVoteException(String message, Throwable cause) {
        super(message, cause);
    }
} 