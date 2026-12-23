---
name: fe-review
description: Review a frontend change before Anand sees it.
argument-hint: "[task number]"
---

Review frontend task: $ARGUMENTS. Do not edit files.

1. Read the task and screen design, then the diff.
2. Check each point:
   - does what the task says, and nothing extra
   - uses only fields in `../docs/api-contract.md`
   - handles loading, empty, error and loaded
   - keeps typed input when a request fails
   - cannot submit twice
   - does not copy business rules from the backend
   - works by keyboard, has labels, and does not rely on colour alone
   - money and dates show their currency and format clearly
   - the task file records what was checked by hand, including one failure
3. Run `npm run build`.

Report "Pass" or "Changes needed". List each finding with file, line, what the adjuster would
see, and whether it is blocking.
