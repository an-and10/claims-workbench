---
name: fe-write-tests
description: Write frontend tests for a task from the adjuster's point of view.
argument-hint: "[task number]"
---

Write tests for frontend task: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the task and its screen design in `../docs/screens/`.
3. Find elements the way a person does, by label, role or visible text.
4. Cover the cases that apply: main path, loading, empty, server error, out-of-date claim,
   double click on submit, and input kept after a failure.
5. Use replies that match `../docs/api-contract.md`.
6. Keep full browser tests for the one or two most important journeys.
7. Run the new tests, then the whole set once at the end.

Done when each "Done when" check has a test, or a stated reason why not.
