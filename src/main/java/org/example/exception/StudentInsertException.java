package org.example.exception;

public class StudentInsertException extends RuntimeException {

    private String error;

    public StudentInsertException(String message) {
        super(message);
        this.error = error;
    }
}
