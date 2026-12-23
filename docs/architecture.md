# Architecture

**Status:** approved by Anand on 2026-12-24.

## 1. Scope

All five features in the brief are designed. Four are built, two of them deeper than the rest
([decision 001](decisions/001-scope.md)). Documents are not built, for lack of time
([decision 024](decisions/024-documents-designed-not-built.md)).

| Feature | Depth | What it covers |
|---|---|---|
| Caseload | Deeper | List with filters, sorted by urgency |
| Status updates | Deeper | Only valid moves, history, out-of-date updates refused |
| Claim detail | Standard | Policy, claimant, incident, amounts, history |
| Documents | Simple | Upload, list, download |
| Messages to repairers | Simple | Send, see the thread; the repairer's side is simulated |

A basic outstanding liability figure is shown for each claim and for the caseload.

### Left out

Proposed by the AI, and approved with the Architecture stage.

- Creating new claims: they arrive from another system, so we use sample data
- Making payments, and editing policies
- A repairer login or portal
- Real email or SMS
- Fraud checks, reports and reassigning claims
- Real login

### Assumptions, easy to change

- **ASSUMPTION:** one sample adjuster is used until Anand settles login and roles.
- Any user can open any claim, and no login is needed for now
  ([decision 022](decisions/022-all-claims-open-to-all-users.md)).

## 2. Entities and claim lifecycle

See [decision 002](decisions/002-one-claim-with-type-details.md) and
[decision 003](decisions/003-claim-lifecycle.md). Exact fields are settled with the API
contract and database.

| Entity | What it means |
|---|---|
| Claim | The centre of everything: type, market, status, amounts, adjuster |
| Motor details / Property details | The fields only one type needs. A claim has exactly one, matching its type |
| Policy | The cover the claim is made against |
| Claimant | The person claiming |
| Adjuster | The person handling the claim |
| Claim event | One line of history: what happened, when and who did it. Never edited |
| Document | A file attached to a claim |
| Repairer | A partner business, such as a garage or builder |
| Message | One message between adjuster and repairer about a claim |

```mermaid
erDiagram
  POLICY ||--o{ CLAIM : covers
  CLAIMANT ||--o{ CLAIM : makes
  ADJUSTER ||--o{ CLAIM : handles
  CLAIM ||--o| MOTOR_DETAILS : "if motor"
  CLAIM ||--o| PROPERTY_DETAILS : "if property"
  CLAIM ||--o{ CLAIM_EVENT : records
  CLAIM ||--o{ DOCUMENT : has
  CLAIM ||--o{ MESSAGE : has
  REPAIRER ||--o{ MESSAGE : "is party to"
```

### Allowed status moves

Any move not in this table is refused. Every move adds a claim event.

| From | To | When |
|---|---|---|
| New | In review | Adjuster starts the review |
| In review | Waiting | Information or a repairer is needed |
| Waiting | In review | What was needed has arrived |
| In review | Approved | Claim is accepted |
| In review | Rejected | Claim is declined |
| Approved | Closed | Work is finished |
| Rejected | Closed | Nothing more to do |
| Closed | In review | Claim is reopened |

```mermaid
stateDiagram-v2
  [*] --> New
  New --> InReview
  InReview --> Waiting
  Waiting --> InReview
  InReview --> Approved
  InReview --> Rejected
  Approved --> Closed
  Rejected --> Closed
  Closed --> InReview
```

## 3. Service boundaries

One Spring Boot service with one database, divided inside by business area.
See [decision 004](decisions/004-one-service-by-business-area.md).

| Area (package) | Owns |
|---|---|
| `claim` | Claims, details, status rules, history, caseload, liability |
| `document` | File checks, storage and file records |
| `message` | Repairers and message threads |
| `shared` | Error format and common settings |

- `document` and `message` use `claim` only through its public service, never its tables.
- `claim` does not depend on `document` or `message`.

```mermaid
flowchart LR
  UI[React frontend] -->|HTTP API| BE
  subgraph BE[Spring Boot service]
    D[document] --> C[claim]
    M[message] --> C
  end
  BE --> DB[(Database)]
```

## 4. API contract

The full contract is in [api-contract.md](api-contract.md).

- Status changes use a dedicated request ([decision 005](decisions/005-dedicated-status-change-request.md)).
- The claim screen loads its parts separately ([decision 006](decisions/006-separate-requests-for-claim-screen.md)).
- The backend tells the frontend which status moves are allowed.

## 5. Database and file storage

- **Data:** PostgreSQL, installed locally ([decision 007](decisions/007-postgresql.md)).
- **Uploaded files:** a folder on disk, with the path saved in the document table
  ([decision 008](decisions/008-files-on-disk.md)). In production, use S3 instead.
- The table holds a path relative to a configured folder. Files are saved under a generated
  name, and the name the adjuster uploaded is kept only as data. The API never returns the path.
- Database address, user and password come from environment variables, never from the repository.

Libraries approved by Anand: Spring Data JPA, the PostgreSQL driver, and Flyway. Flyway creates
the tables and sample data at startup, running each numbered SQL file once.

## 6. Screens and frontend data

Two screens. Detailed designs go in `docs/screens/`.

| Screen | Question it answers | Main content |
|---|---|---|
| Caseload | What needs me first? | Filters and a table, overdue claims first |
| Claim | What is going on, and what can I do next? | Status and next moves, details, history, documents, messages |

### Urgency

Each status has a time limit, counted in calendar days since the claim entered it. Claims past
their limit are shown as overdue and come first ([decision 009](decisions/009-urgency-by-time-limit.md)).
The backend works this out. The limits are kept in backend settings.

**ASSUMPTION, easy to change:** New 1 day, In review 5, Waiting 7, Approved 10, Rejected 2.
Closed has no limit.

### Data handling

- **Server data:** our own code with `fetch` and React state
  ([decision 012](decisions/012-own-data-loading.md), which replaces decision 010). One shared piece of
  code handles loading, errors and reloading, so screens do not repeat it.
- **Filters and page number:** in the page address, so Back and refresh keep them.
- **Form text:** in the form, and kept when a request fails.
- **Language:** JavaScript ([decision 011](decisions/011-javascript.md)).
- **Library approved by Anand:** React Router. Plain CSS, no component library.

## 7. Outstanding liability exposure

The money ProtectYou may still have to pay on claims
([decision 013](decisions/013-liability-counts-open-claims.md)).

- **Default currency: INR.** All money in the app is INR.
- **Outstanding = estimated cost - amount paid**, for New, In review, Waiting and Approved.
- Rejected and Closed claims count as zero. Reopening a claim makes it count again.
- The summary covers the adjuster's whole caseload, not the current filters. It gives one total
  in INR, with the approved part shown separately.
- The backend calculates it from current data on each request. It is not stored.
- Estimate and paid are read only and come from the sample data
  ([decision 014](decisions/014-estimate-read-only.md)).

**ASSUMPTION, easy to change:** outstanding is never below zero, even if more was paid than
estimated.

## 8. Synchronous and asynchronous work

Rule: if the adjuster needs the result to continue, it is synchronous. If it depends on someone
outside, it is asynchronous.

| Action | Type |
|---|---|
| Load caseload, claim and liability | Synchronous |
| Change status | Synchronous |
| Upload a document | Synchronous |
| Save a message | Synchronous |
| Deliver a message to a repairer | Asynchronous, background job |
| Repairer's reply | Asynchronous |

- A message is saved as Sending. A background job delivers it, then marks it Sent or Failed
  ([decision 015](decisions/015-deliver-messages-in-background.md)).
- While a claim is open, the page asks for new messages every 10 seconds
  ([decision 016](decisions/016-page-checks-for-messages.md)).

```mermaid
sequenceDiagram
  actor A as Adjuster
  participant F as Frontend
  participant B as Backend
  participant J as Background job
  participant R as Repairer (simulated)
  A->>F: Send message
  F->>B: POST message
  B->>B: Save message and history line together
  B-->>F: 201, Sending
  J->>R: Deliver, within about 5 seconds
  R-->>J: Simulated reply, at once
  J->>B: Mark Sent and save the reply together
  F->>B: GET messages, every 10 seconds
  B-->>F: Thread with the reply
```

**ASSUMPTIONS, easy to change:** the job runs every 5 seconds. The simulated repairer replies
at the moment of delivery, and the reply is clearly marked as simulated. A real repairer would reply
much later, through a separate request.

## 9. Failures

### Partial writes

- A status change and its history line are saved in one transaction. So are a message and its
  history line.
- An upload saves the file first, then its record and history line in one transaction. If that
  fails, the file is deleted ([decision 017](decisions/017-save-file-before-record.md)).
- A message carries a unique ID from the page, so a retry cannot send it twice
  ([decision 018](decisions/018-unique-message-id.md)).

### Stale data

- A status change includes the claim version the adjuster saw. If the claim has changed since, it
  is refused and the newer claim is shown ([decision 019](decisions/019-refuse-stale-updates.md)).
- Adding a document or message does not change the claim version, so it never blocks a colleague's
  status change.

### Slow responses

Assumptions agreed by Anand:

- Show progress straight away. Stop waiting after 10 seconds, or 60 for uploads.
- After a timeout on a change, say "We could not confirm this was saved" and reload the claim,
  because it may have been saved. Keep what the adjuster typed.
- Try message delivery 3 times, then mark it Failed. The adjuster can send it again as a new message.
