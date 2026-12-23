package com.protectyou.claims.claim;

import java.time.Instant;

/** One claim event, as the API sends it. */
record HistoryLine(long id, ClaimEventType type, Instant at, String by, String summary, String reason) {
}
