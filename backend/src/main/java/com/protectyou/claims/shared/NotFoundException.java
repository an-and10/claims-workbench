package com.protectyou.claims.shared;

/** Something the adjuster asked for does not exist. The message is shown to them, so write it for them. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
