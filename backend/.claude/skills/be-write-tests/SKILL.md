---
name: be-write-tests
description: Write backend tests for a task, covering business rules, API behaviour and failures.
argument-hint: "[task number]"
---

Write tests for backend task: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the task and its part of `../docs/api-contract.md`.
3. Choose the smallest test that proves each point:
   - business rule: plain unit test, no Spring
   - request, response and errors: API test
   - saved data and queries: database test
4. Cover the cases that apply: invalid input, missing claim, status change that is not
   allowed, out-of-date version, repeated request, failure halfway through a write.
5. Name each test after the behaviour it proves.
6. Run the new tests, then `mvn test` once at the end.

Done when each "Done when" check has a test, or a stated reason why not.
