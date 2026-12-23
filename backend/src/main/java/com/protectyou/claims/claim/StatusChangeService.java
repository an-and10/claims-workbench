package com.protectyou.claims.claim;

import com.protectyou.claims.shared.ClaimChangedException;
import com.protectyou.claims.shared.InvalidInputException;
import com.protectyou.claims.shared.MoveNotAllowedException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Moves a claim to another status and records it in the history. */
@Service
class StatusChangeService {

    private final ClaimService claimService;
    private final ClaimRepository claims;
    private final ClaimEventRepository events;
    private final CurrentAdjuster currentAdjuster;
    private final Clock clock;

    StatusChangeService(ClaimService claimService, ClaimRepository claims, ClaimEventRepository events,
            CurrentAdjuster currentAdjuster, Clock clock) {
        this.claimService = claimService;
        this.claims = claims;
        this.events = events;
        this.currentAdjuster = currentAdjuster;
        this.clock = clock;
    }

    /** One transaction: if any step fails, neither the status nor the history line is saved. */
    @Transactional
    ClaimDetail changeStatus(long claimId, StatusChangeRequest request) {
        Claim claim = claimService.getClaim(claimId);
        // First, because an adjuster looking at old data should hear that before anything else.
        checkVersion(claim, request);
        checkMove(claim.getStatus(), request);

        saveChange(claim, request);
        return claimService.find(claimId);
    }

    private void checkVersion(Claim claim, StatusChangeRequest request) {
        if (claim.getVersion() != request.version()) {
            throw new ClaimChangedException();
        }
    }

    private void checkMove(ClaimStatus from, StatusChangeRequest request) {
        AllowedMove move = AllowedMoves.from(from).stream()
                .filter(allowed -> allowed.toStatus() == request.toStatus())
                .findFirst()
                .orElseThrow(() -> moveNotAllowed(from, request.toStatus()));
        if (move.reasonRequired() && request.reason() == null) {
            throw new InvalidInputException("reason", "Give a reason.");
        }
    }

    private void saveChange(Claim claim, StatusChangeRequest request) {
        ClaimStatus from = claim.getStatus();
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS); // As precise as the database.

        claim.moveTo(request.toStatus(), now);
        // Writes the claim now, which raises its version. Fails if someone else changed it a moment ago.
        claims.flush();

        String summary = "Moved from " + from.label() + " to " + request.toStatus().label();
        events.save(new ClaimEvent(claim.getId(), ClaimEventType.STATUS_CHANGED, now, currentAdjuster.name(), summary,
                request.reason()));
    }

    private static MoveNotAllowedException moveNotAllowed(ClaimStatus from, ClaimStatus to) {
        String possible = AllowedMoves.from(from).stream()
                .map(move -> move.toStatus().label())
                .collect(Collectors.joining(", "));
        return new MoveNotAllowedException("This claim is " + from.label() + ", so it cannot be moved to " + to.label()
                + ". Possible next: " + possible + ".");
    }
}
