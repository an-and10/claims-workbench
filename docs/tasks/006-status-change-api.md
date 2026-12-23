# 006: Status change API

- **Side:** backend
- **Depends on:** 004
- **Status:** Done, approved by Anand on 2026-12-24

## Goal

A claim's status can be changed safely, following the rules.

## In scope

- `POST /claims/{id}/status-changes`
- Allowed moves, required reasons and the version check
- Status and history line saved in one transaction

## Out of scope

- Editing any other claim field

## Read first

- `../api-contract.md`: status changes and errors
- `../architecture.md`, sections 2 and 9
- Decisions 003, 005 and 019

## Done when

- [x] The real reply matches the contract
- [x] Tests cover a valid move, a move that is not allowed, and a missing reason
- [x] A test shows an out-of-date version is refused with `CLAIM_CHANGED` and nothing is saved
- [x] A test shows two changes at the same moment cannot both succeed
- [x] A test shows a failure halfway saves neither the status nor the history line
- [x] Reviewer agent has no open blocking findings
