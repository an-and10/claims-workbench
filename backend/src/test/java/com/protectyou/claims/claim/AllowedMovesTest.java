package com.protectyou.claims.claim;

import static com.protectyou.claims.claim.ClaimStatus.APPROVED;
import static com.protectyou.claims.claim.ClaimStatus.CLOSED;
import static com.protectyou.claims.claim.ClaimStatus.IN_REVIEW;
import static com.protectyou.claims.claim.ClaimStatus.NEW;
import static com.protectyou.claims.claim.ClaimStatus.REJECTED;
import static com.protectyou.claims.claim.ClaimStatus.WAITING;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The expected moves are the table in section 2 of architecture.md. */
class AllowedMovesTest {

    private static final boolean NO_REASON = false;
    private static final boolean REASON = true;

    @Test
    void newClaimCanOnlyGoToReview() {
        assertMoves(NEW, new AllowedMove(IN_REVIEW, NO_REASON));
    }

    @Test
    void claimInReviewCanWaitOrBeDecidedAndRejectingNeedsAReason() {
        assertMoves(IN_REVIEW,
                new AllowedMove(APPROVED, NO_REASON),
                new AllowedMove(REJECTED, REASON),
                new AllowedMove(WAITING, NO_REASON));
    }

    @Test
    void waitingClaimCanOnlyGoBackToReview() {
        assertMoves(WAITING, new AllowedMove(IN_REVIEW, NO_REASON));
    }

    @Test
    void approvedClaimCanOnlyBeClosed() {
        assertMoves(APPROVED, new AllowedMove(CLOSED, NO_REASON));
    }

    @Test
    void rejectedClaimCanOnlyBeClosed() {
        assertMoves(REJECTED, new AllowedMove(CLOSED, NO_REASON));
    }

    @Test
    void closedClaimCanOnlyBeReopenedWithAReason() {
        assertMoves(CLOSED, new AllowedMove(IN_REVIEW, REASON));
    }

    private static void assertMoves(ClaimStatus from, AllowedMove... expected) {
        assertThat(AllowedMoves.from(from)).containsExactly(expected);
    }
}
