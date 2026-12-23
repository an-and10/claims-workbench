---
name: fe-write-tests
description: Check a frontend task by hand from the adjuster's point of view. No automated tests (decision 021).
argument-hint: "[task number]"
---

Check frontend task: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the task and its screen design in `../docs/screens/`.
3. Start the backend and frontend, and open the screen in a browser.
4. Try the cases that apply: main path, loading, empty, server error, out-of-date claim,
   double click on submit, input kept after a failure, and keyboard only.
5. Compare the replies with `../docs/api-contract.md`.
6. Record each check and its real result in the task file.

Done when each "Done when" check has a recorded result, or a stated reason why not.
