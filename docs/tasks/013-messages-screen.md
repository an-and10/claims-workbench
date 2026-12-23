# 013: Messages on the claim screen

- **Side:** frontend
- **Depends on:** 005, 012
- **Status:** To do

## Goal

An adjuster can message a repairer and see the reply.

## In scope

- Message thread and send form with a repairer choice
- Sending, Sent and Failed shown in words
- A check every 10 seconds while the claim is open
- The same `requestId` on a retry
- Simulated replies clearly marked

## Out of scope

- Notifications outside the claim screen

## Read first

- `../screens/claim.md`
- `../api-contract.md`: messages and slow responses
- Decisions 016 and 018

## Done when

- [ ] A sent message changes from Sending to Sent, and the reply appears without a page refresh
- [ ] A failed send keeps the typed text, and a retry reuses the same `requestId`
- [ ] Checking stops when the adjuster leaves the claim
- [ ] A failed check keeps the messages already shown
- [ ] Reviewer agent has no open blocking findings
