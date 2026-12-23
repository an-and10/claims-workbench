package com.protectyou.claims.claim;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims/{id}")
class ClaimController {

    private final ClaimService claims;
    private final StatusChangeService statusChanges;

    ClaimController(ClaimService claims, StatusChangeService statusChanges) {
        this.claims = claims;
        this.statusChanges = statusChanges;
    }

    @GetMapping
    ClaimDetail getClaim(@PathVariable long id) {
        return claims.find(id);
    }

    @GetMapping("/events")
    List<HistoryLine> getHistory(@PathVariable long id) {
        return claims.findHistory(id);
    }

    @PostMapping("/status-changes")
    ClaimDetail changeStatus(@PathVariable long id, @Valid @RequestBody StatusChangeRequest request) {
        return statusChanges.changeStatus(id, request);
    }
}
