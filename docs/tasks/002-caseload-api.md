# 002: Caseload API

- **Side:** backend
- **Depends on:** 001
- **Status:** To do

## Goal

The caseload can be read, filtered and sorted with the most urgent claims first.

## In scope

- `GET /claims` with the filters, sorting and paging in the contract
- Time limits for each status, in backend settings
- `dueAt`, `overdue` and `outstanding` for each claim
- The shared error format, used by every later endpoint

## Out of scope

- Liability totals: task 008

## Read first

- `../api-contract.md`: conventions, errors and `GET /claims`
- `../architecture.md`, sections 6 and 7
- Decisions 009 and 013

## Done when

- [ ] The real reply matches the contract
- [ ] Unit tests cover due dates, overdue and outstanding, including closed claims
- [ ] Tests cover sorting by urgency, each filter, and an invalid filter value returning 400
- [ ] Reviewer agent has no open blocking findings
