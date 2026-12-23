package com.protectyou.claims.claim;

import com.protectyou.claims.shared.NotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads one claim and its history. */
@Service
class ClaimService {

    private final ClaimRepository claims;
    private final MotorDetailsRepository motorDetails;
    private final PropertyDetailsRepository propertyDetails;
    private final ClaimEventRepository events;
    private final ClaimRules rules;

    ClaimService(ClaimRepository claims, MotorDetailsRepository motorDetails,
            PropertyDetailsRepository propertyDetails, ClaimEventRepository events, ClaimRules rules) {
        this.claims = claims;
        this.motorDetails = motorDetails;
        this.propertyDetails = propertyDetails;
        this.events = events;
        this.rules = rules;
    }

    @Transactional(readOnly = true)
    ClaimDetail find(long id) {
        return toDetail(getClaim(id));
    }

    @Transactional(readOnly = true)
    List<HistoryLine> findHistory(long id) {
        getClaim(id); // An unknown claim is an error, not an empty history.
        return events.findByClaimIdOrderByOccurredAtDescIdDesc(id).stream()
                .map(ClaimService::toHistoryLine)
                .toList();
    }

    private Claim getClaim(long id) {
        return claims.findById(id).orElseThrow(() -> new NotFoundException("We could not find this claim."));
    }

    private ClaimDetail toDetail(Claim claim) {
        Instant dueAt = rules.dueAt(claim.getStatus(), claim.getStatusSince());
        BigDecimal outstanding = rules.outstanding(claim.getStatus(), claim.getEstimatedCost(), claim.getPaid());
        return new ClaimDetail(
                claim.getId(),
                claim.getVersion(),
                claim.getClaimNumber(),
                claim.getType(),
                claim.getMarket(),
                claim.getStatus(),
                claim.getStatusSince(),
                dueAt,
                rules.isOverdue(dueAt),
                new Money(claim.getEstimatedCost(), claim.getCurrency()),
                new Money(claim.getPaid(), claim.getCurrency()),
                new Money(outstanding, claim.getCurrency()),
                claim.getIncidentDate(),
                claim.getIncidentDescription(),
                toClaimantPart(claim.getClaimant()),
                toPolicyPart(claim.getPolicy()),
                claim.getType() == ClaimType.MOTOR ? findMotorPart(claim.getId()) : null,
                claim.getType() == ClaimType.PROPERTY ? findPropertyPart(claim.getId()) : null,
                AllowedMoves.from(claim.getStatus()));
    }

    private static ClaimDetail.ClaimantPart toClaimantPart(Claimant claimant) {
        return new ClaimDetail.ClaimantPart(claimant.getName(), claimant.getEmail(), claimant.getPhone());
    }

    private static ClaimDetail.PolicyPart toPolicyPart(Policy policy) {
        return new ClaimDetail.PolicyPart(policy.getPolicyNumber(), policy.getValidFrom(), policy.getValidTo());
    }

    private ClaimDetail.MotorPart findMotorPart(long claimId) {
        return motorDetails.findById(claimId)
                .map(motor -> new ClaimDetail.MotorPart(motor.getVehicleRegistration(), motor.getVehicleModel()))
                .orElse(null);
    }

    private ClaimDetail.PropertyPart findPropertyPart(long claimId) {
        return propertyDetails.findById(claimId)
                .map(property -> new ClaimDetail.PropertyPart(property.getAddress(), property.getDamageType()))
                .orElse(null);
    }

    private static HistoryLine toHistoryLine(ClaimEvent event) {
        return new HistoryLine(event.getId(), event.getType(), event.getOccurredAt(), event.getActorName(),
                event.getSummary(), event.getReason());
    }
}
