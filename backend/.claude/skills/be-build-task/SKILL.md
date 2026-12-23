---
name: be-build-task
description: Build one approved backend task from its task file.
argument-hint: "[task number, for example 003]"
---

Build backend task: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the matching file in `../docs/tasks/` and everything under its "Read first".
   Stop if a task it depends on is not done.
3. Say in a few lines what you will change, then set the task to "In progress".
4. Build in this order, skipping what the task does not need: database change, business
   rule, API endpoint, error handling.
5. Add a test for the main path and one failure. Run `mvn test`.
6. Start the app and call the endpoint once. Compare the reply with the API contract.
7. Tick the "Done when" checks you have confirmed and set the task to "In review".

Done when the tests pass and the real reply matches the contract. If something fails, report
the output. Never commit;
suggest a commit message for Anand instead.
