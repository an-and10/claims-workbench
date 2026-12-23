package com.protectyou.claims.message;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface RepairerRepository extends JpaRepository<Repairer, Long> {

    List<Repairer> findAllByOrderByName();
}
