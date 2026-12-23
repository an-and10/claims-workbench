# 020: Use the tester agent on the risky tasks only

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The first plan ran developer, tester and reviewer agents on every task. That is 39 agent runs
for 13 tasks, plus Anand's reviews, within a 5-hour cap.

## Options

- **A. All three agents on every task.** Most thorough, but slow.
- **B. All three on the risky tasks, developer and reviewer on the rest.** Faster, with less
  independent testing on simple tasks.

## Decision

Option B: all three on 001, 002, 006, 007, 010 and 012. Anand accepted the
AI's recommendation: it saves time under the time cap.

## Consequences

- On the other backend tasks, only the developer agent writes tests.
