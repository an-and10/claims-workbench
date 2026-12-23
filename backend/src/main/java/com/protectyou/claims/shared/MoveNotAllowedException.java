package com.protectyou.claims.shared;

/** The claim cannot go to this status from where it is now. The message is shown to the adjuster. */
public class MoveNotAllowedException extends RuntimeException {

    public MoveNotAllowedException(String message) {
        super(message);
    }
}
