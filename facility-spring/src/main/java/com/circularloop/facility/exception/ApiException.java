package com.circularloop.facility.exception;

import java.util.List;

public class ApiException extends RuntimeException {
    private final int status;
    private final List<String> errors;

    public ApiException(int status, String message) {
        this(status, message, List.of());
    }

    public ApiException(int status, String message, List<String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    public int getStatus() { return status; }
    public List<String> getErrors() { return errors; }
}
