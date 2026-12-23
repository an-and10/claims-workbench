# 005: A dedicated request for status changes

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Changing status is one of the two deeper features. Each change has rules, sometimes needs
a reason, and always adds a history line.

## Options

- **A. `POST /claims/{id}/status-changes`** with the new status, reason and claim version.
  States the intent, but each new kind of edit needs its own endpoint.
- **B. `PATCH /claims/{id}`** with any changed fields. One flexible endpoint, but it must
  work out what changed and which rules apply.

## Decision

Option A. Anand gave no reason. The AI recommended it because status is the only claim field
adjusters change in our scope.

## Consequences

- The claim response lists the allowed next moves, so the frontend never copies the rules.
- If adjusters later edit other claim fields, a separate edit endpoint is needed.
