# 025: Separate AI agents, with a person approving each stage

- **Date:** 2026-12-24
- **Decided by:** Anand
- **Note:** the decision was made during project setup. This record was written after the build.

## Context

The brief is large and open, and the time is short. AI can write code quickly, but it can also build the
wrong thing quickly. At the start, it began coding before there was a plan.

## Options

- **A. One AI conversation that builds everything.** Quick to start, but the AI that writes the code also
  judges it, and a wrong turn is found late.
- **B. Agents with separate roles, small tasks and approval by a person.** Takes setup and review time, but
  mistakes are found early, by someone other than the author.

## Decision

Option B. Anand asked for separate agents and skills for the backend and frontend, to show a complex problem
solved as simple tasks. Only Anand approves a stage or a task, and only Anand uses Git.

## Consequences

- Each developer agent works on one small task, with its limits written down.
- A tester agent checks the riskiest tasks ([decision 020](020-tester-on-risky-tasks.md)), and a reviewer
  agent checks every task.
- The checks found real mistakes. The [AI journal](../ai-journal.md) lists them.
- Anand's review time becomes the limit on speed. Tasks that did not depend on each other ran at the same
  time to make up for it.
- This lowers the risk but does not remove it. The README lists the known gaps.
