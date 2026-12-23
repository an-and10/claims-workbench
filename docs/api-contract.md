# API contract

The only agreement between frontend and backend. Change it here first, then in code.

**Status:** approved by Anand on 2026-12-24 with the Architecture stage. It follows the decisions in
`decisions/`. The AI proposed the field names, error codes, page sizes and upload limits.

## Conventions

- Base path `/api`. JSON, except file upload and download.
- Times are UTC in ISO 8601, for example `2026-12-24T09:30:00Z`. Dates are `YYYY-MM-DD`.
- Default currency: INR. All money is INR: `{ "amount": "1250.00", "currency": "INR" }`. The
  amount is a string, so no precision is lost.
- Statuses: `NEW`, `IN_REVIEW`, `WAITING`, `APPROVED`, `REJECTED`, `CLOSED`.
- Claim types: `MOTOR`, `PROPERTY`.

### Error format

Every error uses this shape. `message` is written for an adjuster. `fieldErrors` may be empty.

```json
{
  "code": "MOVE_NOT_ALLOWED",
  "message": "This claim is closed, so it cannot be approved. Reopen it first.",
  "fieldErrors": [{ "field": "text", "message": "Write a message." }]
}
```

| Status | Code | Meaning | What the frontend does |
|---|---|---|---|
| 400 | `INVALID_INPUT` | A field is missing or wrong | Show the message by the field, keep the input |
| 404 | `NOT_FOUND` | Claim, document or repairer does not exist | Say so, link back to the caseload |
| 409 | `MOVE_NOT_ALLOWED` | The status move is not in the allowed table | Show the message, reload the claim |
| 409 | `CLAIM_CHANGED` | Someone changed the claim since it was opened | Keep the input, show the newer claim, let the adjuster decide |
| 413 | `FILE_TOO_LARGE` | Upload is over the limit | Show the limit |
| 415 | `FILE_TYPE_NOT_ALLOWED` | Upload type is not accepted | List the accepted types |
| 500 | `UNEXPECTED` | Something failed on the server | Say it was not saved, keep the input, offer retry |

### Slow responses

The frontend stops waiting after 10 seconds, or 60 for uploads. A change may still have been
saved, so it says "We could not confirm this was saved", keeps the input and reloads the claim.

## Endpoints

| Method and path | Purpose |
|---|---|
| `GET /claims` | Caseload |
| `GET /claims/{id}` | One claim |
| `POST /claims/{id}/status-changes` | Change status |
| `GET /claims/{id}/events` | History |
| `GET /claims/{id}/documents` | List documents |
| `POST /claims/{id}/documents` | Upload a document |
| `GET /claims/{id}/documents/{documentId}/content` | Download a document |
| `GET /claims/{id}/messages` | Message thread |
| `POST /claims/{id}/messages` | Send a message |
| `GET /repairers` | Repairers to choose from |
| `GET /liability-summary` | Outstanding liability for the caseload |

**Decided:** the claim screen loads claim, history, documents and messages with separate
requests ([decision 006](decisions/006-separate-requests-for-claim-screen.md)).

### GET /claims

Filters, all optional: `status`, `type`, `market`, `search` (claim number or claimant name).
An unknown `market` returns an empty list, because the market names are not settled yet.
Sorting: `sort=urgency` (default, most overdue first, then closest to the limit, closed last) or
`sort=newest` (most recently received first).
Paging: `page` from 0, `size` default 20, maximum 100.

```json
{
  "items": [{
    "id": 42,
    "claimNumber": "CLM-0042",
    "type": "MOTOR",
    "market": "MARKET_1",
    "claimantName": "Sample Claimant",
    "status": "WAITING",
    "statusSince": "2026-12-10T08:00:00Z",
    "dueAt": "2026-12-17T08:00:00Z",
    "overdue": true,
    "outstanding": { "amount": "1250.00", "currency": "INR" }
  }],
  "page": 0, "size": 20, "totalItems": 57
}
```

`dueAt` is when the time limit for the current status runs out. It is `null` for closed claims.

### GET /claims/{id}

```json
{
  "id": 42,
  "version": 3,
  "claimNumber": "CLM-0042",
  "type": "MOTOR",
  "market": "MARKET_1",
  "status": "IN_REVIEW",
  "statusSince": "2026-12-20T08:00:00Z",
  "dueAt": "2026-12-25T08:00:00Z",
  "overdue": false,
  "estimatedCost": { "amount": "2000.00", "currency": "INR" },
  "paid": { "amount": "750.00", "currency": "INR" },
  "outstanding": { "amount": "1250.00", "currency": "INR" },
  "incidentDate": "2026-12-10",
  "incidentDescription": "Rear bumper damaged while parked.",
  "claimant": { "name": "Sample Claimant", "email": "claimant@example.com", "phone": "000" },
  "policy": { "policyNumber": "POL-0007", "validFrom": "2026-01-01", "validTo": "2026-12-31" },
  "motorDetails": { "vehicleRegistration": "SAMPLE-1", "vehicleModel": "Sample model" },
  "propertyDetails": null,
  "allowedMoves": [
    { "toStatus": "APPROVED" },
    { "toStatus": "REJECTED" },
    { "toStatus": "WAITING" }
  ]
}
```

- Exactly one of `motorDetails` and `propertyDetails` is filled. `propertyDetails` is
  `{ "address": "...", "damageType": "..." }`.
- The frontend shows `allowedMoves` as they are and never works them out.

### POST /claims/{id}/status-changes

**Decided:** a dedicated request, not a general edit
([decision 005](decisions/005-dedicated-status-change-request.md)).

```json
{ "toStatus": "REJECTED", "reason": "Damage happened before the policy started.", "version": 3 }
```

- `version` is the one the adjuster was looking at.
- `reason` is optional for every move, and is saved in the history if sent. The screen does not ask for
  one yet ([decision 023](decisions/023-no-reasons-for-now.md)).
- Returns 200 with the updated claim, in the same shape as `GET /claims/{id}`.
- Status and history line are saved together, or not at all.
- Errors: `INVALID_INPUT`, `NOT_FOUND`, `MOVE_NOT_ALLOWED`, `CLAIM_CHANGED`.

### GET /claims/{id}/events

Newest first.

```json
[{
  "id": 310, "type": "STATUS_CHANGED", "at": "2026-12-20T08:00:00Z",
  "by": "Sample Adjuster", "summary": "Moved from New to In review", "reason": null
}]
```

Types: `CLAIM_RECEIVED`, `STATUS_CHANGED`, `DOCUMENT_ADDED`, `MESSAGE_SENT`, `MESSAGE_RECEIVED`.

### Documents

**Not built yet** ([decision 024](decisions/024-documents-designed-not-built.md)).

`POST` is `multipart/form-data` with one part named `file`. Returns 201 with the document.
Accepted: PDF, JPEG and PNG, up to 10 MB.

```json
{
  "id": 12, "fileName": "damage-photo.jpg", "contentType": "image/jpeg",
  "sizeBytes": 482113, "uploadedAt": "2026-12-21T10:00:00Z", "uploadedBy": "Sample Adjuster"
}
```

`GET` returns a list of these, newest first. The content endpoint returns the file as a download.
Upload errors: `INVALID_INPUT`, `NOT_FOUND`, `FILE_TOO_LARGE`, `FILE_TYPE_NOT_ALLOWED`.

### Messages

`POST` body, with text up to 2000 characters:

```json
{ "requestId": "7f3b1c52-0d7e-4c55-9d0a-2f5c8e1b6a10", "repairerId": 5, "text": "Can you send an estimate?" }
```

- `requestId` is a UUID made by the page. A retry uses the same one; a new message uses a new one.
- Returns 201 with the message. If the `requestId` was already saved, returns 200 with that saved
  message and sends nothing.
- `GET` returns the thread, oldest first.

```json
{
  "id": 88, "repairer": { "id": 5, "name": "Sample Repairer" },
  "direction": "SENT", "deliveryStatus": "SENDING", "simulated": false,
  "text": "Can you send an estimate?", "at": "2026-12-21T10:05:00Z"
}
```

- `direction` is `SENT` or `RECEIVED`.
- `deliveryStatus` is `SENDING`, `SENT` or `FAILED`, and `null` for received messages.
- `simulated` is true for automatic replies from the simulated repairer.
- The frontend repeats `GET` every 10 seconds while the claim is open.
- Errors: `INVALID_INPUT`, `NOT_FOUND`.

### GET /repairers

`[{ "id": 5, "name": "Sample Repairer", "trade": "MOTOR" }]`

### GET /liability-summary

One total in INR. `approvedPart` is included in `outstanding`, not added to it.
It covers the adjuster's whole caseload, not the current filters. `openClaims` counts New, In review,
Waiting and Approved.

```json
{ "currency": "INR", "outstanding": "48200.00", "approvedPart": "12500.00", "openClaims": 23 }
```

## Still open

Market names, for Anand to settle. `MARKET_1` to `MARKET_6` are **assumed** placeholders.
