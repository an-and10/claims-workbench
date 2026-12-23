# 024: Documents are designed but not built

- **Date:** 2026-12-24
- **Decided by:** Anand. Changes part of [decision 001](001-scope.md)

## Context

Decision 001 planned all five features. After caseload, status changes and liability, there was not
enough time left for both documents and messages.

## Options

- **A. Build documents, leave out messages.** Shows how a half-finished save is handled across a file
  and the database.
- **B. Build messages, leave out documents.** Shows background work, retries and slow partners.
- **C. Build both.** Covers the whole brief, but leaves less time for the README and the walkthrough.

## Decision

Option B, against the AI's recommendation of A. Anand's reason: time is very limited, and the next part
is more important.

## Consequences

- The document design stays: architecture, API contract, decisions 008 and 017, and tasks 010 and 011.
  No document table was created.
- The document endpoints in the contract do not exist yet. The README lists this as a known gap.
- Building tasks 010 and 011 is the first next step.
