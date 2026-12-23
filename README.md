# Claims Workbench

A claims workbench for insurance adjusters, built with a Spring Boot backend and a
React frontend.

**Status:** in progress. The caseload screen works, with filters, sorting and paging. Each claim
opens with its details and history, and its status can be changed. The liability total has an API but is
not on the screen yet. Messages are still to come. Documents are
designed but not built.

| Folder | Contents |
|---|---|
| `backend/` | Java 21 and Spring Boot project, with its agents and skills |
| `frontend/` | React 19 project, with its agents and skills |
| `docs/` | [Workflow](docs/workflow.md), [approvals](docs/approvals.md), [AI journal](docs/ai-journal.md), task template |

## Run locally

You need Java 21, Maven, Node.js 20 and PostgreSQL (built with version 17).

1. Create two empty databases: `claims_workbench` for the app, and `claims_workbench_test` for the
   tests.

   ```
   createdb -U postgres claims_workbench
   createdb -U postgres claims_workbench_test
   ```

2. Copy `backend/.env.example` to `backend/.env` and put in your database user and password.
   Git ignores `.env`.
3. In `backend/`, run `mvn spring-boot:run`. The first start creates the tables and 30 made-up claims.
4. In a second terminal, in `frontend/`, run `npm install` and then `npm run dev`. Open
   http://localhost:5173.
5. To run the tests, run `mvn test` in `backend/`. If it says `'url' must start with "jdbc"`,
   `TEST_DB_URL` is missing from `.env`.

Sample dates are set when the data is first created, so more claims become overdue each day. For
fresh dates, drop and recreate the `claims_workbench` database, then start the app again.

## How AI was used

AI agents wrote the plans and code in small tasks. Anand directed the work: they made the design
choices, reviewed each task before approving it, and did all the Git work. Some examples of where
their review changed the result:

- **Stopped early coding.** The AI started on the backend before there was a plan. Anand required an
  approved architecture first.
- **Overrode the AI's advice.** They chose PostgreSQL over H2, files on disk over files in the database,
  JavaScript over TypeScript, and our own data loading over TanStack Query.
- **Asked for simpler code.** They found the caseload query too complicated. It was rewritten as two
  readable queries, and simplicity became a rule for every agent.
- **Improved the frontend structure.** They asked for separate folders for hooks and helpers, shared API
  paths, and clearer handling of different errors.

The [AI journal](docs/ai-journal.md) has the full record, including what the AI got wrong.

## Key design decisions

To be written once the architecture is approved.

## Known gaps and next steps

- **No document upload.** It is designed, but there was no time to build it
  ([decision 024](docs/decisions/024-documents-designed-not-built.md)). This is the first next step. Files
  would be stored on disk locally, and in S3 in production.
- **No login.** Anyone who can reach the app can open every claim. Real use needs login and a check on
  who may see each claim ([decision 022](docs/decisions/022-all-claims-open-to-all-users.md)).
- **The estimate is read only.** It cannot be corrected when a quote arrives
  ([decision 014](docs/decisions/014-estimate-read-only.md)).
- **No reason when rejecting or reopening a claim.** The history does not say why. The API already
  accepts an optional reason, so the next step is a form for it
  ([decision 023](docs/decisions/023-no-reasons-for-now.md)).
- **No automated frontend tests.** With limited time, automated tests cover the backend, where the
  business rules are. Anand tests each screen by hand
  ([decision 021](docs/decisions/021-no-automated-frontend-tests.md)). Next step: add tests for the main
  screens.

More to be added during the build.
