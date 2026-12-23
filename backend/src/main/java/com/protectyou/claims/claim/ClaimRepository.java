package com.protectyou.claims.claim;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ClaimRepository extends JpaRepository<Claim, Long> {

    /** A filter that is null is ignored. The search is always a pattern, and "%" matches everything. */
    String MATCHING_CLAIMS = """
            select claim
            from Claim claim
            join fetch claim.claimant claimant
            where claim.adjusterId = :adjusterId
              and (:status is null or claim.status = :status)
              and (:type is null or claim.type = :type)
              and (:market is null or claim.market = :market)
              and (lower(claim.claimNumber) like lower(:search) escape '!'
                   or lower(claimant.name) like lower(:search) escape '!')
            """;

    @Query(MATCHING_CLAIMS + "order by claim.receivedAt desc, claim.id desc")
    Page<Claim> findNewestFirst(long adjusterId, ClaimStatus status, ClaimType type, String market, String search,
            Pageable page);

    /**
     * Sorts by the same due date as {@link ClaimRules#dueAt}. Closed claims have none, so they come last.
     * "cast(... as Long) second" turns a number into that many seconds.
     */
    @Query(MATCHING_CLAIMS + """
            order by case
                when claim.status = NEW then claim.statusSince + cast(:newSeconds as Long) second
                when claim.status = IN_REVIEW then claim.statusSince + cast(:inReviewSeconds as Long) second
                when claim.status = WAITING then claim.statusSince + cast(:waitingSeconds as Long) second
                when claim.status = APPROVED then claim.statusSince + cast(:approvedSeconds as Long) second
                when claim.status = REJECTED then claim.statusSince + cast(:rejectedSeconds as Long) second
            end asc nulls last, claim.id asc
            """)
    Page<Claim> findMostUrgentFirst(long adjusterId, ClaimStatus status, ClaimType type, String market, String search,
            long newSeconds, long inReviewSeconds, long waitingSeconds, long approvedSeconds, long rejectedSeconds,
            Pageable page);

    List<Claim> findByAdjusterId(long adjusterId);
}
