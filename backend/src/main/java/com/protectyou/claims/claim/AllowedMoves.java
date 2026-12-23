package com.protectyou.claims.claim;

import java.util.List;

/** The only table of status moves, from section 2 of architecture.md. A move that is not here is not allowed. */
final class AllowedMoves {

    private AllowedMoves() {
    }

    static List<AllowedMove> from(ClaimStatus status) {
        return switch (status) {
            case NEW, WAITING -> List.of(AllowedMove.to(ClaimStatus.IN_REVIEW));
            case IN_REVIEW -> List.of(
                    AllowedMove.to(ClaimStatus.APPROVED),
                    AllowedMove.withReasonTo(ClaimStatus.REJECTED),
                    AllowedMove.to(ClaimStatus.WAITING));
            case APPROVED, REJECTED -> List.of(AllowedMove.to(ClaimStatus.CLOSED));
            case CLOSED -> List.of(AllowedMove.withReasonTo(ClaimStatus.IN_REVIEW));
        };
    }
}
