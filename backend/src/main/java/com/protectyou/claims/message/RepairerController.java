package com.protectyou.claims.message;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RepairerController {

    private final RepairerRepository repairers;

    RepairerController(RepairerRepository repairers) {
        this.repairers = repairers;
    }

    @GetMapping("/api/repairers")
    List<RepairerChoice> getRepairers() {
        return repairers.findAllByOrderByName().stream()
                .map(repairer -> new RepairerChoice(repairer.getId(), repairer.getName(), repairer.getTrade()))
                .toList();
    }
}
