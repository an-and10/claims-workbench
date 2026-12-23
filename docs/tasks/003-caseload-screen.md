# 003: Caseload screen

- **Side:** frontend
- **Depends on:** 002
- **Status:** In progress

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

- [ ] The caseload shows real data from the backend
- [ ] Loading, empty and error states each work
- [ ] Back and refresh keep the filters
- [ ] Checked by hand: with a slowed network, a late reply does not replace newer results
- [ ] The screen works by keyboard only
- [ ] Reviewer agent has no open blocking findings
