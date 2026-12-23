# 008: Liability summary API

- **Side:** backend
- **Depends on:** 002
- **Status:** To do

## Goal

The outstanding liability for the caseload can be read for each currency.

## In scope

- `GET /liability-summary`
- Worked out from current data on each request

## Out of scope

- Converting between currencies
- Editing the estimate

## Read first

- `../api-contract.md`: `GET /liability-summary`
- `../architecture.md`, section 7
- Decisions 013 and 014

## Done when

- [ ] The real reply matches the contract
- [ ] Tests show rejected and closed claims count as zero, and currencies are never added together
- [ ] A test shows a claim paid above its estimate counts as zero
- [ ] Reviewer agent has no open blocking findings
