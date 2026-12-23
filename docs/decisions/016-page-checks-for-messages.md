# 016: The page checks for new messages every 10 seconds

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Delivery results and repairer replies arrive after the adjuster has sent a message.

## Options

- **A. The page asks again every 10 seconds** while a claim is open. Simple, but replies can be
  up to 10 seconds late and most checks find nothing.
- **B. The server pushes updates.** Instant, but must handle dropped connections and missed
  updates.

## Decision

Option A. Anand gave no reason. The AI recommended it because repairers take hours to reply, so
10 seconds does not matter.

## Consequences

- Checking must stop when the adjuster leaves the claim.
- A failed check must not clear the messages already shown.
