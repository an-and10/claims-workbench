# 011: JavaScript for the frontend

- **Date:** 2026-12-24
- **Decided by:** Anand, against the AI's recommendation

## Context

The frontend depends on the field names in the API contract.

## Options

- **A. TypeScript.** Catches wrong field names before running, with a little more setup.
- **B. JavaScript.** Quicker to start, but those mistakes appear only when running.

## Decision

Option B. Anand gave no reason. The AI had recommended option A.

## Consequences

- Wrong field names are not caught before running. To reduce the risk, all API calls sit in
  one place. Tests were meant to help too, but decision 021 leaves out automated frontend tests.
