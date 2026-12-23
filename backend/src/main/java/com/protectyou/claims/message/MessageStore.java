package com.protectyou.claims.message;

import com.protectyou.claims.claim.ClaimHistory;
import com.protectyou.claims.shared.NotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every change to messages. Each method is one transaction: all of it is saved, or nothing. */
@Service
class MessageStore {

    private final MessageRepository messages;
    private final RepairerRepository repairers;
    private final ClaimHistory claimHistory;
    private final Clock clock;

    MessageStore(MessageRepository messages, RepairerRepository repairers, ClaimHistory claimHistory, Clock clock) {
        this.messages = messages;
        this.repairers = repairers;
        this.claimHistory = claimHistory;
        this.clock = clock;
    }

    /** Saves the message as Sending, with its history line. */
    @Transactional
    Message saveNew(long claimId, SendMessageRequest request) {
        claimHistory.checkClaimExists(claimId);
        Repairer repairer = repairers.findById(request.repairerId())
                .orElseThrow(() -> new NotFoundException("We could not find this repairer."));

        Instant now = now();
        Message message = messages.save(
                Message.toSend(claimId, repairer, request.text(), now, request.requestId()));
        claimHistory.addMessageSent(claimId, repairer.getName(), now);
        return message;
    }

    /** Marks the message as Sent, and saves the repairer's reply with its history line. */
    @Transactional
    void saveDelivered(long messageId, String replyText) {
        Message message = messages.findById(messageId).orElseThrow();
        message.markSent();

        Instant now = now();
        messages.save(message.simulatedReply(replyText, now));
        claimHistory.addMessageReceived(message.getClaimId(), message.getRepairer().getName(), now);
    }

    @Transactional
    void saveFailedAttempt(long messageId) {
        messages.findById(messageId).orElseThrow().recordFailedAttempt();
    }

    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS); // As precise as the database.
    }
}
