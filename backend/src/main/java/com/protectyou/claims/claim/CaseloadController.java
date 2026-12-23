package com.protectyou.claims.claim;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CaseloadController {

    private final CaseloadService caseload;

    CaseloadController(CaseloadService caseload) {
        this.caseload = caseload;
    }

    @GetMapping("/api/claims")
    CaseloadPage getCaseload(@Valid CaseloadRequest request) {
        return caseload.find(request);
    }
}
