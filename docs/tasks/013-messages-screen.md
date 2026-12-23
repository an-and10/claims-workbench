# 013: Messages on the claim screen

- **Side:** frontend
- **Depends on:** 005, 012
- **Status:** Done, approved by Anand on 2026-12-24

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

- [x] A sent message changes from Sending to Sent, and the reply appears without a page refresh
- [x] A failed send keeps the typed text, and a retry reuses the same `requestId`
- [x] Checking stops when the adjuster leaves the claim
- [x] A failed check keeps the messages already shown
- [x] Reviewer agent has no open blocking findings

## Checked by hand

On 2026-12-24, in Chrome driven by a throwaway script, against the real backend and the sample
claims. Slow, lost and failed replies were simulated in the browser. All checks passed.

- **Send:** Sending and the history line show at once. Sent, the simulated reply and its history line
  follow without a refresh.
- **Always Fails Garage:** ends as Failed, in words. Sending the same text again is a new message.
- **No answer to a send** (no connection, over 10 seconds, unreadable): "We could not confirm this was
  sent...", the text stays, and nothing is resent by itself. Send again uses the same `requestId`, and the
  backend has one message. With another text or repairer, it has two.
- **Errors:** no repairer, empty text, over 2000 characters and a server error each show a message, and
  the text stays.
- **Double click:** one request, with a quick and a slow reply.
- **Checks every 10 seconds:** silent. A failed one keeps the thread. The next one waits for a slow one
  to finish. None are sent after leaving or switching claims.
- **Repairers or messages fail:** the rest of the claim still works, and Try again loads them.
- **Switching claims while sending:** no message or draft of the other claim shows.
- **Keyboard, and 1280 and 390 pixels wide:** all work.
- **Still working:** status buttons, history, Back with its filters, and the caseload.
