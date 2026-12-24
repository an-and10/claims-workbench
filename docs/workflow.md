# How we use AI on this project

We turn one large problem into small tasks. Each task goes to an agent with one job,
and a person approves each stage.

```mermaid
flowchart LR
  A[Brief] --> B["/plan-architecture"]
  B --> C{Anand approves architecture}
  C --> D["/split-into-tasks"]
  D --> E{Anand approves coding}
  E --> F[Developer agent: one task]
  F --> G[Tester agent]
  G --> H[Reviewer agent]
  H -->|changes needed| F
  H -->|passed| I[Anand reviews and commits]
  I --> F
```

The tester agent runs only on the riskiest tasks: 001, 002, 006, 007, 010 and 012
([decision 020](decisions/020-tester-on-risky-tasks.md)). On other tasks the developer's work goes
straight to the reviewer.

There are no automated frontend tests. Agents check each screen in the browser, then Anand tests it by
hand before approving it ([decision 021](decisions/021-no-automated-frontend-tests.md)).

## Why it works this way

- **The author is not the judge.** One agent writes the code, and another checks it.
- **Small tasks.** Each task file says what is in scope, what is not, and when it is done.
- **Approval by a person.** Only Anand approves a stage or a task, and only Anand uses Git.
- **Corrections become rules.** When Anand asked for simpler code and clearer folders, both were written into
  the `CLAUDE.md` files, so later agents followed them.

The reasons are in [decision 025](decisions/025-separate-agents-with-human-approval.md), and the
[AI journal](ai-journal.md) shows what the checks found.

## Agents and skills

- An **agent** is who does the work. It has one role and only the tools it needs.
- A **skill** is how one kind of task is done. It is a short set of steps with a clear finish.

| Step | Backend agent | Backend skills | Frontend agent | Frontend skills |
|---|---|---|---|---|
| Design | `backend-architect` | `/be-design-data`, `/be-design-api` | `frontend-architect` | `/fe-design-screen` |
| Build | `backend-developer` | `/be-build-task` | `frontend-developer` | `/fe-build-task`, `/fe-connect-api` |
| Test | `backend-tester` | `/be-write-tests` | `frontend-tester` | `/fe-write-tests` |
| Review | `backend-reviewer` | `/be-review` | `frontend-reviewer` | `/fe-review` |

Shared skills in the root folder: `/plan-architecture`, `/split-into-tasks`, `/log-journal`.

## Where to start Claude Code

| Work | Start in |
|---|---|
| Architecture, task splitting | the root folder |
| Backend task | `backend/` |
| Frontend task | `frontend/` |

Agents are found from the folder you start in, up to the root. Starting in `backend/`
gives you the backend agents plus the shared skills. The root folder has no agents.

## Example: one backend task

1. Start Claude Code in `backend/`.
2. `/be-build-task 003`
3. "Use the backend-tester agent on task 003."
4. "Use the backend-reviewer agent on task 003."
5. Read the change yourself, commit it, then run `/log-journal`.
