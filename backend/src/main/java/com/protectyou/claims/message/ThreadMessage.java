package com.protectyou.claims.message;

import java.time.Instant;

/** One message in a claim's thread, as the API sends it. */
record ThreadMessage(long id, RepairerPart repairer, Direction direction, DeliveryStatus deliveryStatus,
        boolean simulated, String text, Instant at) {

    record RepairerPart(long id, String name) {
    }

    static ThreadMessage from(Message message) {
        Repairer repairer = message.getRepairer();
        return new ThreadMessage(
                message.getId(),
                new RepairerPart(repairer.getId(), repairer.getName()),
                message.getDirection(),
                message.getDeliveryStatus(),
                message.isSimulated(),
                message.getText(),
                message.getCreatedAt());
    }
}
