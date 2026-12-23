# 003: Caseload screen

- **Side:** frontend
- **Depends on:** 002
- **Status:** Done, approved by Anand on 2026-12-24

## Goal

An adjuster can see which claims need them first, and filter the list.

## In scope

- App shell with React Router and plain CSS
- Forward `/api` calls from the Vite dev server to the backend
- Shared API code: loading, errors, reloading, time limits, and ignoring late replies
- Caseload table with filters, sorting and paging, kept in the page address
- Overdue shown in words, not only colour

## Out of scope

- The claim screen: task 005

## Read first

- `../screens/caseload.md`, written first with `/fe-design-screen caseload`
- `../api-contract.md`: conventions, errors and `GET /claims`
- Decisions 011 and 012

## Done when

- [x] The caseload shows real data from the backend
- [x] Loading, empty and error states each work
- [x] Back and refresh keep the filters
- [x] Checked by hand: with a slowed network, a late reply does not replace newer results
- [x] The screen works by keyboard only
- [x] Reviewer agent has no open blocking findings

## Checked by hand

On 2026-12-24, in Chrome driven by a throwaway script, against the real backend and the 30 sample
claims. All checks passed.

- **Data:** all 20 rows on page 1 match the API. For Due, the script compared overdue or not; the
  number of days was checked by eye on a few rows.
- **Filters:** status, type, market, search (Enter and button) and both sorts match the API. Changing
  a filter goes back to page 1.
- **Address:** Back, Forward and refresh keep the filters and page. A filter that is not valid shows
  the API's message and Clear filters.
- **Late reply:** the first reply was delayed by 2.5 seconds. It arrived after the newer one and was
  ignored.
- **Failures:** with the backend stopped, rows stay and are marked as possibly out of date. Try again
  works after a restart. With no answer, the error appears after 10 seconds.
- **Empty:** "No claims match these filters." is real. "You have no claims." used a simulated reply,
  because the sample adjuster always has claims.
- **Keyboard:** search, filter and paging work without a mouse, and focus is always visible.
- **Width:** 1280, 1024, 768 and 390 pixels. Below about 930 pixels the table scrolls sideways.
- **After the review:** searching again for the same text now loads the claims again, and the failed
  reload message mentions the page number. Both were checked in Chrome.
- **After Anand's review:** the files were reorganised and error handling was improved. The full run
  was repeated. Its last part, stopping and restarting the backend, failed once because the test
  backend did not come back, and passed when run again. The cause was not found. Eight kinds of
  failed reply each show the right message.
- **Build:** `npm run build` passes.
