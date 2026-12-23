package com.protectyou.claims.message;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.util.UUID;

/** One message between the adjuster and a repairer about a claim. */
@Entity
class Message {

    private static final int MAX_DELIVERY_ATTEMPTS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long claimId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Repairer repairer;
    @Enumerated(EnumType.STRING)
    private Direction direction;
    private String text;
    private Instant createdAt;
    private boolean simulated;
    /** Only for a message we send, like the two fields below it. */
    private UUID requestId;
    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus;
    private int deliveryAttempts;

    /** Needed by JPA. */
    protected Message() {
    }

    private Message(Long claimId, Repairer repairer, Direction direction, String text, Instant createdAt) {
        this.claimId = claimId;
        this.repairer = repairer;
        this.direction = direction;
        this.text = text;
        this.createdAt = createdAt;
    }

    /** A new message to a repairer. The background job delivers it. */
    static Message toSend(Long claimId, Repairer repairer, String text, Instant createdAt, UUID requestId) {
        Message message = new Message(claimId, repairer, Direction.SENT, text, createdAt);
        message.requestId = requestId;
        message.deliveryStatus = DeliveryStatus.SENDING;
        return message;
    }

    /** An automatic reply to this message. Every reply is simulated, because there are no real repairers yet. */
    Message simulatedReply(String replyText, Instant receivedAt) {
        Message reply = new Message(claimId, repairer, Direction.RECEIVED, replyText, receivedAt);
        reply.simulated = true;
        return reply;
    }

    void markSent() {
        deliveryAttempts++;
        deliveryStatus = DeliveryStatus.SENT;
    }

    /** Stays Sending, so the next run tries again, until the last attempt has failed. */
    void recordFailedAttempt() {
        deliveryAttempts++;
        if (deliveryAttempts >= MAX_DELIVERY_ATTEMPTS) {
            deliveryStatus = DeliveryStatus.FAILED;
        }
    }

    Long getId() {
        return id;
    }

    Long getClaimId() {
        return claimId;
    }

    Repairer getRepairer() {
        return repairer;
    }

    Direction getDirection() {
        return direction;
    }

    String getText() {
        return text;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    boolean isSimulated() {
        return simulated;
    }

    DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }
}
