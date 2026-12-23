---
name: fe-connect-api
description: Connect a screen or action to the backend API, including slow, failed and out-of-date responses.
argument-hint: "[endpoint or feature]"
---

Connect to the API: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the endpoint in `../docs/api-contract.md`. Stop if it is not there.
3. Call it through the shared API code. Do not call the backend directly from a component.
4. Handle each error the contract lists with a message that says what to do next.
5. For a slow response, show progress and prevent a double submit.
6. For an out-of-date claim, keep the adjuster's input, show the newer version and let them
   decide.
7. After a successful change, refresh every view that shows the changed data.

Done when success, each listed error and a slow response have been tried and behave as described.
