package com.protectyou.claims.claim;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;

interface ClaimRepository extends Repository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    /** Loads the claimants in the same query, instead of one extra query for each claim. */
    @Override
    @EntityGraph(attributePaths = "claimant")
    Page<Claim> findAll(Specification<Claim> specification, Pageable pageable);
}
