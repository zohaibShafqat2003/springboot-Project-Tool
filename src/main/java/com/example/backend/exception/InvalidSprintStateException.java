package com.example.backend.exception;

public class InvalidSprintStateException extends RuntimeException {
    public InvalidSprintStateException(String message) {
        super(message);
    }
}