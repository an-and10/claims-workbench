package com.protectyou.claims.claim;

import java.time.Instant;
import org.springframework.stereotype.Service;

/** The only part of the claim area that other areas may use. A history line is saved in the caller's transaction. */
@Service
public class ClaimHistory {

    private final ClaimService claims;
    private final ClaimEventRepository events;
    private final CurrentAdjuster currentAdjuster;

    ClaimHistory(ClaimService claims, ClaimEventRepository events, CurrentAdjuster currentAdjuster) {
        this.claims = claims;
        this.events = events;
        this.currentAdjuster = currentAdjuster;
    }

    public void checkClaimExists(long claimId) {
        claims.getClaim(claimId);
    }

    public void addMessageSent(long claimId, String repairerName, Instant at) {
        events.save(new ClaimEvent(claimId, ClaimEventType.MESSAGE_SENT, at, currentAdjuster.name(),
                "Message sent to " + repairerName, null));
    }

    public void addMessageReceived(long claimId, String repairerName, Instant at) {
        events.save(new ClaimEvent(claimId, ClaimEventType.MESSAGE_RECEIVED, at, repairerName,
                "Message received from " + repairerName, null));
    }
}
