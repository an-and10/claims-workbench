package com.protectyou.claims.message;

import com.protectyou.claims.claim.ClaimHistory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/** Reads a claim's message thread, and accepts new messages. {@link DeliveryJob} delivers them later. */
@Service
class MessageService {

    private final MessageRepository messages;
    private final MessageStore store;
    private final ClaimHistory claimHistory;

    MessageService(MessageRepository messages, MessageStore store, ClaimHistory claimHistory) {
        this.messages = messages;
        this.store = store;
        this.claimHistory = claimHistory;
    }

    List<ThreadMessage> findThread(long claimId) {
        claimHistory.checkClaimExists(claimId); // An unknown claim is an error, not an empty thread.
        return messages.findByClaimIdOrderByCreatedAtAscIdAsc(claimId).stream()
                .map(ThreadMessage::from)
                .toList();
    }

    /** A request ID that was already saved returns that message, and sends nothing. */
    SendResult send(long claimId, SendMessageRequest request) {
        Optional<SendResult> earlier = findEarlier(request.requestId());
        if (earlier.isPresent()) {
            return earlier.get();
        }
        try {
            return new SendResult(ThreadMessage.from(store.saveNew(claimId, request)), true);
        } catch (DataIntegrityViolationException exception) {
            // The same request arrived twice at the same moment, and the database refused the second one.
            return findEarlier(request.requestId()).orElseThrow(() -> exception);
        }
    }

    private Optional<SendResult> findEarlier(UUID requestId) {
        return messages.findByRequestId(requestId)
                .map(message -> new SendResult(ThreadMessage.from(message), false));
    }
}
