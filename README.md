# Claims Workbench

A claims workbench for insurance adjusters, built with a Spring Boot backend and a
React frontend.

**Status:** in progress. The backend creates its database and sample claims. There are no
endpoints or screens yet.

| Folder | Contents |
|---|---|
| `backend/` | Java 21 and Spring Boot project, with its agents and skills |
| `frontend/` | React 19 project, with its agents and skills |
| `docs/` | [Workflow](docs/workflow.md), [approvals](docs/approvals.md), [AI journal](docs/ai-journal.md), task template |

## Run locally

You need Java 21, Maven and PostgreSQL (built with version 17).

1. Create two empty databases: `claims_workbench` for the app, and `claims_workbench_test` for the
   tests.

   ```
   createdb -U postgres claims_workbench
   createdb -U postgres claims_workbench_test
   ```

2. Copy `backend/.env.example` to `backend/.env` and put in your database user and password.
   Git ignores `.env`.
3. In `backend/`, run `mvn spring-boot:run`. The first start creates the tables and 30 made-up claims.
4. To run the tests, run `mvn test` in `backend/`. If it says `'url' must start with "jdbc"`,
   `TEST_DB_URL` is missing from `.env`.

Sample dates are set when the data is first created, so more claims become overdue each day. For
fresh dates, drop and recreate the `claims_workbench` database, then start the app again.

## Key design decisions

To be written once the architecture is approved.

## Known gaps and next steps

To be written during the build.
