package com.protectyou.claims.claim;

import org.springframework.stereotype.Component;

/** The only place that decides who is using the app. Change it here when there is a login. */
@Component
class CurrentAdjuster {

    private final ClaimSettings settings;
    private final AdjusterRepository adjusters;

    CurrentAdjuster(ClaimSettings settings, AdjusterRepository adjusters) {
        this.settings = settings;
        this.adjusters = adjusters;
    }

    long id() {
        return settings.sampleAdjusterId();
    }

    String name() {
        return adjusters.findById(id()).orElseThrow().getName();
    }
}
