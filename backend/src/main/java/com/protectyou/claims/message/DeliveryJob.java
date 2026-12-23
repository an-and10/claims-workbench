package com.protectyou.claims.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Delivers waiting messages in the background. They wait in the database, so a restart loses none of them.
 * There is no transaction here, so a slow repairer never keeps one open. {@link MessageStore} saves each result.
 */
@Component
class DeliveryJob {

    private static final Logger log = LoggerFactory.getLogger(DeliveryJob.class);

    private final MessageRepository messages;
    private final RepairerSystem repairerSystem;
    private final MessageStore store;

    DeliveryJob(MessageRepository messages, RepairerSystem repairerSystem, MessageStore store) {
        this.messages = messages;
        this.repairerSystem = repairerSystem;
        this.store = store;
    }

    /**
     * The next run starts only after this one has finished, so two runs never deliver the same message.
     * This assumes one running copy of the app.
     */
    @Scheduled(initialDelayString = "${messages.delivery-interval}", fixedDelayString = "${messages.delivery-interval}")
    void deliverWaitingMessages() {
        for (Message message : messages.findByDeliveryStatusOrderById(DeliveryStatus.SENDING)) {
            try {
                deliver(message);
            } catch (RuntimeException exception) {
                // The result was not saved, so the message is still Sending and the next run takes it again.
                // This does not count as one of the 3 attempts.
                log.error("Could not save the delivery result of message {}", message.getId(), exception);
            }
        }
    }

    private void deliver(Message message) {
        String reply;
        try {
            reply = repairerSystem.deliver(message);
        } catch (RuntimeException exception) {
            log.warn("Could not deliver message {}: {}", message.getId(), exception.getMessage());
            store.saveFailedAttempt(message.getId());
            return;
        }
        store.saveDelivered(message.getId(), reply);
    }
}
