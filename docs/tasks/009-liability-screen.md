# 009: Liability summary on the caseload

- **Side:** frontend
- **Depends on:** 003, 008
- **Status:** Done, approved by Anand on 2026-12-24 after their own manual test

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

- [x] The total shows INR and is labelled as the whole caseload, not the filtered list
- [x] If the summary fails, the caseload still works
- [x] Reviewer agent has no open blocking findings

## Checked by hand

On 2026-12-24, in Chrome driven by a throwaway script, against the real backend and the sample
claims. Slow and failed replies were simulated in the browser.

- **Numbers:** the same as the API, and equal to the sum of all 30 claims and of the approved ones.
- **Filters, sort, search and pages:** the total does not change and is not asked for again.
- **Refresh:** asks once more for both the claims and the total.
- **After a rejection:** back on the caseload, the total is lower by exactly that claim's amount.
- **Total fails or takes over 10 seconds:** its own message, and the claims still work. Try again, by
  keyboard, loads only the total. If a Refresh fails, the message replaces the old total.
- **Claims fail:** the total still shows, and Try again loads the claims.
- **Loading:** "Loading...", and the page does not move when the total appears.
- **Width:** 1280 and 390 pixels, with no sideways scrolling.
- **Build:** `vite build` passes, run in a copy of the project.
- **Not checked:** a real screen reader.
