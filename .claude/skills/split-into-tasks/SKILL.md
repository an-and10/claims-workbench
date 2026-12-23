---
name: split-into-tasks
description: Split the approved architecture into small, ordered backend and frontend tasks.
disable-model-invocation: true
---

1. Read `docs/approvals.md`. Stop if Architecture is not approved.
2. Read `docs/architecture.md` and `docs/api-contract.md`.
3. Copy `docs/tasks/TEMPLATE.md` to `docs/tasks/NNN-short-name.md` for each task.
4. Keep each task small: one side, one goal, reviewable in one sitting.
5. Order tasks so that the first few give one working path from screen to database.
6. List the tasks in order in `docs/tasks/README.md`, with what each depends on.

Done when every approved feature has a task, every task has checks under "Done when",
and Anand has seen the order. Do not start building.
