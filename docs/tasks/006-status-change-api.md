# 006: Status change API

- **Side:** backend
- **Depends on:** 004
- **Status:** In progress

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

- [ ] The real reply matches the contract
- [ ] Tests cover a valid move, a move that is not allowed, and a missing reason
- [ ] A test shows an out-of-date version is refused with `CLAIM_CHANGED` and nothing is saved
- [ ] A test shows two changes at the same moment cannot both succeed
- [ ] A test shows a failure halfway saves neither the status nor the history line
- [ ] Reviewer agent has no open blocking findings
