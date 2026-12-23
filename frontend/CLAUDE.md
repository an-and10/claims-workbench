# Frontend

React 19, built with Vite. The approval gate in `../CLAUDE.md` applies.

TypeScript or JavaScript, the component library, routing and data handling are not decided
yet. They will be in `../docs/architecture.md`. Do not assume them.

## Rules for all frontend work

- Get data only through the API in `../docs/api-contract.md`. No made-up fields.
- Business rules belong to the backend. Show the actions the API allows, do not work them out.
- Every screen that loads data handles four states: loading, empty, error and loaded.
- Never lose what an adjuster typed because a request failed.
- Everything works by keyboard, and every input has a label. Never use colour alone for status.
- Ask before adding a dependency to `package.json`.

## Commands (once there is code)

- Install: `npm install`
- Run: `npm run dev`
- Build: `npm run build`
