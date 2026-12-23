# Frontend

React 19, built with Vite. The approval gate in `../CLAUDE.md` applies.

JavaScript, React Router, plain CSS and our own `fetch` code. The details are in
`../docs/architecture.md`, with the reasons in `../docs/decisions/`. If something is missing
there, ask Anand.

## Rules for all frontend work

- Get data only through the API in `../docs/api-contract.md`. No made-up fields.
- Business rules belong to the backend. Show the actions the API allows, do not work them out.
- Every screen that loads data handles four states: loading, empty, error and loaded.
- Never lose what an adjuster typed because a request failed.
- Everything works by keyboard, and every input has a label. Never use colour alone for status.
- No automated frontend tests (`../docs/decisions/021-no-automated-frontend-tests.md`). Check by hand
  in the browser against the running backend, and record what was checked in the task file.
- Keep code simple enough for any developer to follow: short methods, plain names, and no clever
  shortcuts. If a simpler version does the job, use it.
- Keep `src/` tidy: hooks in `hooks/`, shared helpers, labels and constants in `utils/`, API calls in
  `api/`, and each screen in its own folder. API paths come from `utils/constants.js`.
- Ask before adding a dependency to `package.json`.

## Commands (once there is code)

- Install: `npm install`
- Run: `npm run dev`
- Build: `npm run build`
