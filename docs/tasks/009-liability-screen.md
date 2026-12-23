# 009: Liability summary on the caseload

- **Side:** frontend
- **Depends on:** 003, 008
- **Status:** To do

## Goal

An adjuster can see how much their open claims may still cost.

## In scope

- One total in INR above the caseload, with the approved part shown separately
- Loaded separately from the claim list

## Out of scope

- Charts

## Read first

- `../screens/caseload.md`
- `../api-contract.md`: `GET /liability-summary`

## Done when

- [ ] The total shows INR and is labelled as the whole caseload, not the filtered list
- [ ] If the summary fails, the caseload still works
- [ ] Reviewer agent has no open blocking findings
