package com.protectyou.claims.claim;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LiabilityController {

    private final LiabilityService liability;

    LiabilityController(LiabilityService liability) {
        this.liability = liability;
    }

    @GetMapping("/api/liability-summary")
    LiabilitySummary getSummary() {
        return liability.summarise();
    }
}
