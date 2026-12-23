package com.protectyou.claims.claim;

import org.springframework.stereotype.Component;

/** The only place that decides whose caseload is shown. Change it here when there is a login. */
@Component
class CurrentAdjuster {

    private final ClaimSettings settings;

    CurrentAdjuster(ClaimSettings settings) {
        this.settings = settings;
    }

    long id() {
        return settings.sampleAdjusterId();
    }
}
