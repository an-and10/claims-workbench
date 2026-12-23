# 007: Change status on the claim screen

- **Side:** frontend
- **Depends on:** 005, 006
- **Status:** To do

## Goal

An adjuster can move a claim forward and is never silently overwritten.

## In scope

- A button for each move in `allowedMoves`
- A reason form when one is required
- Refresh the claim and history after a change
- Messages for a changed claim, a refused move and a timeout

## Out of scope

- Changing the status of several claims at once

## Read first

- `../screens/claim.md`
- `../api-contract.md`: status changes, errors and slow responses
- Decisions 005 and 019

## Done when

- [ ] Only the moves the backend allows are shown
- [ ] With the same claim open in two tabs, the second change is refused, the newer claim is shown and the typed reason is kept
- [ ] A double click sends one request
- [ ] After a timeout, the adjuster is told the change could not be confirmed and the claim reloads
- [ ] Reviewer agent has no open blocking findings
