# 008: Liability summary API

- **Side:** backend
- **Depends on:** 002
- **Status:** Done, approved by Anand on 2026-12-24 after their own manual test

## Goal

The outstanding liability for the caseload can be read as one total in INR.

## In scope

- `GET /liability-summary`
- Worked out from current data on each request

## Out of scope

- Any currency other than INR
- Editing the estimate

## Read first

- `../api-contract.md`: `GET /liability-summary`
- `../architecture.md`, section 7
- Decisions 013 and 014

## Done when

- [x] The real reply matches the contract
- [x] Tests show rejected and closed claims count as zero, and the total is in INR
- [x] A test shows a claim paid above its estimate counts as zero
- [x] Reviewer agent has no open blocking findings
