package com.example.labka.exception;

public class FieldValidationException extends BadRequestException {
    private final String field;

    public FieldValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}

