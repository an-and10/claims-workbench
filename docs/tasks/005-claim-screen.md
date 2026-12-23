# 005: Claim screen

- **Side:** frontend
- **Depends on:** 003, 004
- **Status:** In progress

## Goal

An adjuster can open a claim and see what is going on.

## In scope

- Claim screen opened from the caseload
- Status, due date, amounts, claimant, policy, incident, and motor or property details
- History, loaded separately from the claim

## Out of scope

- Status buttons: task 007
- Documents and messages: tasks 011 and 013

## Read first

- `../screens/claim.md`, written first with `/fe-design-screen claim`
- `../api-contract.md`: `GET /claims/{id}` and events
- Decision 006

## Done when

- [ ] A motor and a property claim each show the right details
- [ ] If history fails, the claim still shows and history can be retried
- [ ] An unknown claim shows a clear message and a link to the caseload
- [ ] Reviewer agent has no open blocking findings
