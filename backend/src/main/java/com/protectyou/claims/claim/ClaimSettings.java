package com.protectyou.claims.claim;

import java.time.Duration;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** The "claims." values in application.properties. A status without a time limit is never overdue. */
@ConfigurationProperties("claims")
record ClaimSettings(Map<ClaimStatus, Duration> timeLimits, long sampleAdjusterId) {
}
