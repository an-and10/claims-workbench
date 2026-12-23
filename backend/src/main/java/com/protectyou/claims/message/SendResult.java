package com.protectyou.claims.message;

/** The saved message, and whether this request saved it or an earlier one with the same request ID did. */
record SendResult(ThreadMessage message, boolean isNew) {
}
