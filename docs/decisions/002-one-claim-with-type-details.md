# 002: One claim with a details part for each type

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The workbench covers motor and property claims. They share most fields and steps, but
each has some fields of its own.

## Options

- **A. One claim plus motor or property details.** One caseload and one set of status
  rules, but the code must pick the right details for each type.
- **B. Two separate claim types.** Each can change freely, but the rules are duplicated and
  a combined caseload is harder.

## Decision

Option A. Anand gave no reason. The AI recommended it because adjusters work from one list
and both types follow the same steps.

## Consequences

- A claim must have exactly one details part, and it must match the claim's type.
- We would revisit this if the two processes became truly different.
