# Claims Workbench

A web app for insurance claims adjusters at ProtectYou Insurance: caseload, claim
detail, status updates, documents and messages to partner repairers. It covers
motor and property claims.

## Approval gate (read first)

`docs/approvals.md` lists each stage and whether Anand has approved it.

- Until **Architecture** is approved, write plans in `docs/` only.
- Until **Coding** is approved, do not create any `.java`, `.js`, `.jsx`, `.ts`
  or `.tsx` file.
- Only Anand approves a stage. Never mark a stage approved without their explicit yes.

## Layout

- `backend/`: Java 21, Spring Boot. Has its own agents, skills and `CLAUDE.md`.
- `frontend/`: React 19. Has its own agents, skills and `CLAUDE.md`.
- `docs/`: workflow, approvals, tasks, AI Working Journal.

## Working rules

- Work on one task file from `docs/tasks/` at a time.
- The API contract in `docs/` is the only agreement between the two sides. Change it
  there first, then in code.
- If a choice is not settled in `docs/`, ask Anand. Do not decide silently.
- Log real AI interactions with `/log-journal`. Never invent an entry.
- Never run `git init`, `git add`, `git commit` or `git push`. Anand does all Git work.
  When a step is finished, list the changed files and suggest a commit message.
