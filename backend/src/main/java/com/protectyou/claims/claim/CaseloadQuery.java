package com.protectyou.claims.claim;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Turns an adjuster's filters into one of the two caseload queries in {@link ClaimRepository}. */
@Component
class CaseloadQuery {

    private final ClaimRepository claims;
    private final ClaimSettings settings;

    CaseloadQuery(ClaimRepository claims, ClaimSettings settings) {
        this.claims = claims;
        this.settings = settings;
    }

    Page<Claim> find(long adjusterId, CaseloadRequest request) {
        String market = StringUtils.hasText(request.market()) ? request.market() : null;
        String search = searchPattern(request.search());
        Pageable page = PageRequest.of(request.page(), request.size());

        if (request.sort().equals("newest")) {
            return claims.findNewestFirst(adjusterId, request.status(), request.type(), market, search, page);
        }
        return claims.findMostUrgentFirst(adjusterId, request.status(), request.type(), market, search,
                limitInSeconds(ClaimStatus.NEW), limitInSeconds(ClaimStatus.IN_REVIEW),
                limitInSeconds(ClaimStatus.WAITING), limitInSeconds(ClaimStatus.APPROVED),
                limitInSeconds(ClaimStatus.REJECTED), page);
    }

    private long limitInSeconds(ClaimStatus status) {
        return settings.timeLimits().get(status).toSeconds();
    }

    /** "ann" becomes "%ann%". The database treats % and _ as "anything", so ! marks them as plain text. */
    private static String searchPattern(String search) {
        if (!StringUtils.hasText(search)) {
            return "%";
        }
        String plainText = search.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + plainText + "%";
    }
}
