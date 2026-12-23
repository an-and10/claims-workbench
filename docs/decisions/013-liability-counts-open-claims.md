# 013: Liability counts every open claim

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The brief asks what the system needs to know about outstanding liability exposure.

## Options

- **A. Every open claim,** estimate minus paid. Shows the full possible cost, but includes
  claims that may be rejected.
- **B. Approved claims only.** Shows accepted cost, but hides money still at risk.

## Decision

Option A. Anand gave no reason. The AI recommended it because exposure means what we might owe.

## Consequences

- The approved part is shown separately, so accepted cost is still visible.
- The figure is only as good as the estimates, which are read only (decision 014).
