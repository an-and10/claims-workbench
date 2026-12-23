package com.protectyou.claims.shared;

/** One field is missing or wrong. The message is shown to the adjuster next to that field. */
public class InvalidInputException extends RuntimeException {

    private final String field;

    public InvalidInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
