package com.protectyou.claims.shared;

import java.util.List;

/** The one shape every error reply uses. */
record ApiError(Code code, String message, List<InvalidField> fieldErrors) {

    enum Code { INVALID_INPUT, NOT_FOUND, MOVE_NOT_ALLOWED, CLAIM_CHANGED, UNEXPECTED }

    record InvalidField(String field, String message) {
    }
}
