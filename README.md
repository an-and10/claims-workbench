# Claims Workbench

A claims workbench for insurance adjusters, built with a Spring Boot backend and a
React frontend.

**What works:** a caseload with filters, sorting, paging and the total still outstanding. Each claim
opens with its details and history. Adjusters can change its status and exchange messages with
repairers, who are simulated. Documents are designed but not built.

| Folder | Contents |
|---|---|
| `backend/` | Java 21 and Spring Boot project, with its agents and skills |
| `frontend/` | React 19 project, with its agents and skills |
| `docs/` | [Workflow](docs/workflow.md), [approvals](docs/approvals.md), [AI journal](docs/ai-journal.md), [architecture](docs/architecture.md), [API contract](docs/api-contract.md), tasks and decisions |

## Features and screenshots

All names and amounts are made up. The orange boxes were added to the pictures and are not part of the app.

### Caseload

![Caseload screen with six numbered areas](docs/images/caseload.png)

1. **Outstanding total:** what may still have to be paid on the whole caseload, and how much of it is approved.
2. **Search:** by claim number or claimant name.
3. **Filters:** by status, type and market.
4. **Sorting:** most urgent first, or newest first.
5. **Urgency:** each status has a time limit. Claims past it are marked as overdue.
6. **Paging:** 20 claims on each page.

Filters can be combined. Here they show only motor claims in review:

![Caseload filtered to motor claims in review](docs/images/caseload-filtered.png)

### Claim

![Claim screen with five numbered areas](docs/images/claim.png)

1. **Next step:** only the moves allowed from the current status.
2. **Amounts:** outstanding, estimated and paid.
3. **History:** every status change and message, with who and when.
4. **New message:** write to a partner repairer.
5. **Conversation:** shows whether each message was sent or failed. Replies appear without a refresh.

### Status changes

| Status | Buttons shown |
|---|---|
| New | Start review |
| In review | Approve, Reject, Mark as waiting |
| Waiting | Resume review |
| Approved or Rejected | Close claim |
| Closed | Reopen |

After a change, the page confirms it and shows the next buttons:

![A saved status change with the next buttons](docs/images/status-change.png)

If a colleague changed the claim first, the change is refused and the latest claim is shown:

![A refused status change on a claim that someone else changed](docs/images/status-refused.png)

## Run locally

You need Java 21, Maven, Node.js 20.19 or later, and PostgreSQL (built with version 17).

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

The [architecture](docs/architecture.md) gives the full picture, and [docs/decisions](docs/decisions)
has the options and trade-offs behind each choice. The main ones:

| Decision | Why | What it costs |
|---|---|---|
| Spring Boot | Transactions, validation and scheduled jobs are built in, and this app needs all three | More setup than a small framework |
| React | The claim screen has parts that load, fail and refresh separately, which suits components | Routing and data loading are up to us |
| [PostgreSQL](docs/decisions/007-postgresql.md) | Claims data is strongly linked, and it is close to production | It must be installed to run the app |
| [One backend service](docs/decisions/004-one-service-by-business-area.md), divided into claims and messages | Simple to run, and one transaction can cover related changes | The parts cannot be scaled separately |
| [A dedicated request for status changes](docs/decisions/005-dedicated-status-change-request.md) | All the rules for moving a claim are in one place, on the backend | One more endpoint |
| [Refuse a change based on an out-of-date claim](docs/decisions/019-refuse-stale-updates.md) | Nobody silently undoes a colleague's decision | Sometimes an adjuster repeats a step |
| [Save messages first, deliver in the background](docs/decisions/015-deliver-messages-in-background.md) | A slow repairer never blocks the adjuster, and a restart loses nothing | A delivery status and a background job |
| [A unique ID on each message](docs/decisions/018-unique-message-id.md) | Trying again after a lost reply never saves the message twice | One extra field and a database rule |
| [The page asks for new messages every 10 seconds](docs/decisions/016-page-checks-for-messages.md) | Simple, and fast enough for this work | A reply can show up to 10 seconds late |
| [Liability counts every open claim](docs/decisions/013-liability-counts-open-claims.md) | It shows what may still have to be paid: estimate minus paid | It is an estimate, not a final amount |
| [Our own data loading, in JavaScript](docs/decisions/012-own-data-loading.md) | Few libraries, and every line can be explained | We handle errors and late replies ourselves |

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
- **The history does not show a failed delivery.** It says "Message sent to" as soon as a message is saved.
  The conversation shows whether it was sent or failed.
- **One running copy of the backend.** With two copies, both could deliver the same message. The next step
  is to let each copy lock the messages it takes.
- **No automated frontend tests.** With limited time, automated tests cover the backend, where the
  business rules are. Anand tests each screen by hand
  ([decision 021](docs/decisions/021-no-automated-frontend-tests.md)). Next step: add tests for the main
  screens.
- **Local use only.** The page makes message IDs with a browser feature that works only on `localhost` or
  HTTPS, so a deployed version needs HTTPS.
