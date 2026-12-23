# 019: Refuse a status change based on an out-of-date claim

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Two people may have the same claim open.

## Options

- **A. Refuse and show the newer claim.** Sometimes makes an adjuster repeat a step.
- **B. Last save wins.** Never interrupts, but can silently undo a colleague's decision.

## Decision

Option A. Anand accepted the AI's recommendation: the last save must not silently undo a
colleague's decision.

## Consequences

- The adjuster's typed reason is kept, and they decide again after seeing the newer claim.
- After a timeout, retrying a change that was in fact saved is refused safely.
