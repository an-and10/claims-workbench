package com.protectyou.claims.claim;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface ClaimEventRepository extends JpaRepository<ClaimEvent, Long> {

    /** Newest first. Events at the same moment keep a fixed order. */
    List<ClaimEvent> findByClaimIdOrderByOccurredAtDescIdDesc(long claimId);
}
