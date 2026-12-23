# 004: Claim detail and history API

- **Side:** backend
- **Depends on:** 002
- **Status:** Done, approved by Anand on 2026-12-24

## Goal

One claim and its history can be read, including the moves allowed next.

## In scope

- `GET /claims/{id}` and `GET /claims/{id}/events`
- The table of allowed status moves, used to fill `allowedMoves`

## Out of scope

- Changing the status: task 006

## Read first

- `../api-contract.md`: `GET /claims/{id}` and events
- `../architecture.md`, section 2
- Decisions 002, 003 and 006

## Done when

- [x] The real replies match the contract for a motor and a property claim
- [x] A unit test covers the allowed moves from all six statuses
- [x] An unknown claim returns 404 in the shared error format
- [x] Reviewer agent has no open blocking findings
