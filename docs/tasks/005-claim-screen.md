# 005: Claim screen

- **Side:** frontend
- **Depends on:** 003, 004
- **Status:** Done, approved by Anand on 2026-12-24 after their own manual test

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

- [x] A motor and a property claim each show the right details
- [x] If history fails, the claim still shows and history can be retried
- [x] An unknown claim shows a clear message and a link to the caseload
- [x] Reviewer agent has no open blocking findings

## Checked by hand

On 2026-12-24, in Chrome driven by a throwaway script, against the real backend and the sample
claims. All checks passed. Failed, slow and empty replies were simulated in the browser.

- **Data:** every field of motor claim CLM-0025 and property claim CLM-0030 matches the API. History
  is newest first, with each reason under its line.
- **Back to caseload:** keeps the filters and page, also after a browser refresh. From a direct link
  it opens the full caseload.
- **History fails:** the claim still shows. Try again loads only the history.
- **Claim fails:** on first load the history still shows, and Try again works. On Refresh the claim
  stays, marked as possibly out of date. With no answer, the error appears after 10 seconds.
- **Unknown claim:** the API's message and the link to the caseload. No Try again, no history.
- **Loading:** both loading texts show. Refresh loads the claim and its history again. An empty
  history shows its message.
- **Switching claims:** the previous claim is never shown, and its late reply is ignored.
- **Times:** in a New York time zone the incident date stays the same and history times are local.
- **Keyboard:** the claim link, Back to caseload and Refresh work without a mouse.
- **Width:** 1280 and 390 pixels. At 390 the columns become one, with no sideways scrolling.
- **Caseload again:** rows, a filter, paging and search still work.
- **After the review:** the page now always has a main heading, and the out-of-date message names the
  claim or the history. The failure, unknown claim and back link checks were repeated in Chrome.
- **Build:** `vite build` passes, run in a copy of the project.
