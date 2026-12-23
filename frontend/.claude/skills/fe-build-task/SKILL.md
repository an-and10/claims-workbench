---
name: fe-build-task
description: Build one approved frontend task from its task file.
argument-hint: "[task number, for example 004]"
---

Build frontend task: $ARGUMENTS

1. Read `../docs/approvals.md`. Stop if Coding is not approved.
2. Read the matching file in `../docs/tasks/` and everything under its "Read first".
   Stop if a task it depends on is not done.
3. Say in a few lines what you will change, then set the task to "In progress".
4. Build in this order: layout, real data using `/fe-connect-api`, actions, then the loading,
   empty and error states.
5. Add a test for the main path and one failure, then run the tests and `npm run build`.
6. Open the screen against the running backend. Try the main path, a failure, and keyboard only.
7. Tick the "Done when" checks you have confirmed and set the task to "In review".

Done when it works against the real backend. If something fails, report the output. Never commit;
suggest a commit message for Anand instead.
