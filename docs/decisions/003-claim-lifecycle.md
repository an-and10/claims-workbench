# 003: Six claim statuses, with waiting and reopening

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Status updates are one of the two deeper features (decision 001). The statuses decide what
the caseload can show about claims that need attention.

## Options

- **A. Six statuses:** New, In review, Waiting, Approved, Rejected, Closed, with reopening.
  Shows which claims are stuck, but has more rules to build and test.
- **B. Four statuses, one direction:** New, In review, then Approved or Rejected. Quicker,
  but a claim waiting on a repairer looks the same as one being ignored.

## Decision

Option A. Anand accepted the AI's recommendation: Waiting helps the caseload show what needs
attention.

## Consequences

- The rules are one table of allowed moves, kept in the backend only.
- Rejecting and reopening were planned to need a reason. [Decision 023](023-no-reasons-for-now.md)
  leaves that out for now.
- A mistaken approval can only be undone by closing and then reopening the claim.
