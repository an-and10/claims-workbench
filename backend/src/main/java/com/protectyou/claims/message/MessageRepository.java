package com.protectyou.claims.message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Each query loads the repairer with the message, because its name is always needed. */
interface MessageRepository extends JpaRepository<Message, Long> {

    /** Oldest first. Messages at the same moment keep a fixed order. */
    @EntityGraph(attributePaths = "repairer")
    List<Message> findByClaimIdOrderByCreatedAtAscIdAsc(long claimId);

    @EntityGraph(attributePaths = "repairer")
    Optional<Message> findByRequestId(UUID requestId);

    @EntityGraph(attributePaths = "repairer")
    List<Message> findByDeliveryStatusOrderById(DeliveryStatus deliveryStatus);
}
