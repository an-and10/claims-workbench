# 021: No automated frontend tests

- **Date:** 2026-12-24
- **Decided by:** Anand, against the AI's recommendation

## Context

The frontend had no test libraries.

## Options

- **A. Vitest with React Testing Library.** Catches later breakage, but adds development
  dependencies and time.
- **B. Manual checks only.** Quicker, but nothing catches a later change that breaks a screen.

## Decision

Option B, against the AI's recommendation. Anand's reason: with a 5-hour cap, testing time goes into
the backend, where the business rules are. Anand tests every frontend task by hand.

## Consequences

- Frontend checks are done by hand and recorded in each task file.
- With JavaScript as well (decision 011), wrong field names can go unnoticed until someone opens
  the screen.
- The README lists this as a known gap. Automated tests for the caseload and status change are a
  sensible first next step.
