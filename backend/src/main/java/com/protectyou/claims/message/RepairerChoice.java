package com.protectyou.claims.message;

/** One repairer to choose from, as the API sends it. */
record RepairerChoice(long id, String name, Trade trade) {
}
