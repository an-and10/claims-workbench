package com.protectyou.claims.claim;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaBuilder.SimpleCase;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Nulls;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Filters, sorts and pages the caseload in the database. */
@Component
class CaseloadQuery {

    private final ClaimRepository claims;
    private final ClaimSettings settings;

    CaseloadQuery(ClaimRepository claims, ClaimSettings settings) {
        this.claims = claims;
        this.settings = settings;
    }

    Page<Claim> find(long adjusterId, CaseloadRequest request) {
        Specification<Claim> order = request.sort().equals("newest") ? newestFirst() : mostUrgentFirst();
        return claims.findAll(matching(adjusterId, request).and(order),
                PageRequest.of(request.page(), request.size()));
    }

    private Specification<Claim> matching(long adjusterId, CaseloadRequest request) {
        return (claim, query, builder) -> {
            List<Predicate> filters = new ArrayList<>();
            filters.add(builder.equal(claim.get("adjusterId"), adjusterId));
            if (request.status() != null) {
                filters.add(builder.equal(claim.get("status"), request.status()));
            }
            if (request.type() != null) {
                filters.add(builder.equal(claim.get("type"), request.type()));
            }
            if (StringUtils.hasText(request.market())) {
                filters.add(builder.equal(claim.get("market"), request.market()));
            }
            if (StringUtils.hasText(request.search())) {
                // The database lowers both sides, so accented letters are treated the same way. The text is
                // sent as a parameter, not inside the SQL, so a failed query never logs a claimant's name.
                Expression<String> pattern = builder.lower(
                        ((HibernateCriteriaBuilder) builder).value(containing(request.search().strip())));
                filters.add(builder.or(
                        builder.like(builder.lower(claim.get("claimNumber")), pattern, '\\'),
                        builder.like(builder.lower(claim.get("claimant").get("name")), pattern, '\\')));
            }
            return builder.and(filters.toArray(Predicate[]::new));
        };
    }

    /** Puts a backslash before % and _, which otherwise mean "anything" in a database search. */
    private static String containing(String search) {
        return "%" + search.replaceAll("[\\\\%_]", "\\\\$0") + "%";
    }

    private static Specification<Claim> newestFirst() {
        return (claim, query, builder) -> {
            query.orderBy(builder.desc(claim.get("receivedAt")), builder.desc(claim.get("id")));
            return null;
        };
    }

    private Specification<Claim> mostUrgentFirst() {
        return (claim, query, builder) -> {
            query.orderBy(builder.asc(dueAt(claim, builder), Nulls.LAST), builder.asc(claim.get("id")));
            return null;
        };
    }

    /** The same rule as {@link ClaimRules#dueAt}, for the database to sort by. */
    private Expression<Instant> dueAt(Root<Claim> claim, CriteriaBuilder builder) {
        SimpleCase<ClaimStatus, Instant> dueAt = builder.selectCase(claim.get("status"));
        settings.timeLimits().forEach((status, limit) -> dueAt.when(status,
                ((HibernateCriteriaBuilder) builder).addDuration(claim.<Instant>get("statusSince"), limit)));
        return dueAt;
    }
}
