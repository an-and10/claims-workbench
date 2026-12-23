# Tasks, in build order

| Order | Task | Side | Depends on |
|---|---|---|---|
| 1 | [001 Claim tables and sample data](001-claim-tables-and-sample-data.md) | Backend | none |
| 2 | [002 Caseload API](002-caseload-api.md) | Backend | 001 |
| 3 | [003 Caseload screen](003-caseload-screen.md) | Frontend | 002 |
| 4 | [004 Claim detail and history API](004-claim-detail-api.md) | Backend | 002 |
| 5 | [005 Claim screen](005-claim-screen.md) | Frontend | 003, 004 |
| 6 | [006 Status change API](006-status-change-api.md) | Backend | 004 |
| 7 | [007 Change status on the claim screen](007-status-change-screen.md) | Frontend | 005, 006 |
| 8 | [008 Liability summary API](008-liability-api.md) | Backend | 002 |
| 9 | [009 Liability summary on the caseload](009-liability-screen.md) | Frontend | 003, 008 |
| 10 | [010 Documents API](010-documents-api.md) | Backend | 004 |
| 11 | [011 Documents on the claim screen](011-documents-screen.md) | Frontend | 005, 010 |
| 12 | [012 Messages API and background delivery](012-messages-api.md) | Backend | 004 |
| 13 | [013 Messages on the claim screen](013-messages-screen.md) | Frontend | 005, 012 |

- **First working path:** tasks 001 to 003 go from the database to the screen.
- **Core, built first:** 001 to 007 cover the two deeper features, caseload and status.
- **Not built:** documents, tasks 010 and 011, for lack of time (decision 024). Their design stays.
- **If time runs short:** tasks are cut from the end. Message depth goes first (decision 001).
- **Before 003 and 005:** the screen designs `docs/screens/caseload.md` and `docs/screens/claim.md`
  are written with `/fe-design-screen`. They are documents, so they do not need Coding approval.
- **Agents:** developer, tester and reviewer on 001, 002, 006, 007, 010 and 012. Developer and
  reviewer on the rest (decision 020).
- **Frontend checks are done by hand** in the browser, not with automated tests (decision 021).
- **Finish:** complete the README and prepare the walkthrough, after the last task.
