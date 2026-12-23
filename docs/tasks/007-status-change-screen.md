# 007: Change status on the claim screen

- **Side:** frontend
- **Depends on:** 005, 006
- **Status:** Done, approved by Anand on 2026-12-24 after their own manual test

## Goal

An adjuster can move a claim forward and is never silently overwritten.

## In scope

- A button for each move in `allowedMoves`
- Refresh the claim and history after a change
- Messages for a changed claim, a refused move and a timeout

## Out of scope

- Asking for a reason (decision 023)
- Changing the status of several claims at once

## Read first

- `../screens/claim.md`
- `../api-contract.md`: status changes, errors and slow responses
- Decisions 005, 019 and 023

## Done when

- [x] Only the moves the backend allows are shown
- [x] With the same claim open in two tabs, the second change is refused and the newer claim is shown
- [x] A double click sends one request
- [x] After a timeout, the adjuster is told the change could not be confirmed and the claim reloads
- [x] Reviewer agent has no open blocking findings

## Checked by hand

On 2026-12-24, in Chrome driven by a throwaway script, against the real backend and the sample
claims. All checks passed. Slow, failed and missing replies were simulated in the browser.

- **Buttons:** right for all six statuses, in the order the API sends.
- **Moves:** all 8 work. Each sends one request, then shows the confirmation, the new status, the new
  history line and the new buttons.
- **Two tabs:** the second change is refused with the API's message, nothing is saved and the newer
  claim shows. A move on the newer claim then works.
- **Move no longer allowed:** the API's message, and the claim loads again.
- **Double click:** one request, with a slow reply and with a quick one. The quick one first failed:
  the second click pressed the next button and approved the claim. The buttons now stay disabled for
  0.8 seconds, which also covers a slow triple click.
- **No answer in 10 seconds:** "We could not confirm this was saved.", once where it was saved and once
  where it was not. The claim shows the real status, and nothing is sent again by itself.
- **No connection or an unreadable reply:** the same message. If the claim cannot load again, it
  stays, marked as possibly out of date.
- **Server error (500):** "This was not saved.", and trying again works.
- **Messages:** stay while the claim loads again. They clear on the next move or on Refresh.
- **Keyboard:** two moves made without a mouse. After a change, Tab goes to the first new button.
- **Width:** 1280 and 390 pixels, with no sideways scrolling.
- **Still working:** Back to caseload keeps the filter and shows the new status, an unknown claim shows
  no buttons, and history still shows the reasons in the sample data.
- **Not checked:** a real screen reader.
- **After the tester and reviewer:** the wait was raised from 0.5 to 0.8 seconds, because a slow triple
  click still approved a claim. Seven moves, four click patterns, a held Enter key and two tabs were
  checked again.
- **Anand's manual test:** all passed, including the full status cycle.
- **Build:** `vite build` passes, run in a copy of the project.

## Known limits, accepted by Anand

- After a failed Approve, the next Tab on the keyboard goes to Reject.
- If a change is saved but the claim cannot load again, the old status and buttons stay next to "Saved".
  Pressing one is refused safely.
- An adjuster who leaves the page while a change is being saved is not told if it fails.
