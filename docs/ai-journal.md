# AI Working Journal

A running log of real decisions and exchanges. Add entries with `/log-journal`.
Each entry says who decided. Nothing is added after the fact to look better.

## 2026-12-24: Backend language

- **Asked:** AI asked Anand to choose between Spring Boot and .NET.
- **AI suggested:** Spring Boot, because it could be built and tested straight away.
- **Anand decided:** Spring Boot.

## 2026-12-24: AI moved too fast, Anand stopped it

- **What happened:** After Anand said "let's build this", the AI started preparing the
  backend build before any project setup or architecture plan existed.
- **Anand overrode:** No Java or React files before approval. Set up the project first,
  plan the architecture next, and code only after approval.
- **Result:** The rule is written into `CLAUDE.md` and `docs/approvals.md`, which every
  agent must follow.

## 2026-12-24: Agents and skills for both sides

- **Anand directed:** Java 21 and React 19. Backend and frontend each get their own
  agents and skills with specific instructions, to show a complex problem being
  solved as simple tasks.
- **AI chose, open to change:** One Git repository with two self-contained folders,
  because the brief asks for "a Git repository". Four agents for each side.

## 2026-12-24: Git belongs to Anand

- **What happened:** The AI made three local commits while setting up the project.
- **Anand overrode:** The AI must not commit anything. Anand does all Git work.
- **Result:** The commits were removed, the files kept, and the rule added to `CLAUDE.md`.

## 2026-12-24: Scope of the workbench

- **Asked:** AI was asked to plan the architecture, starting with scope.
- **AI suggested:** All five features with caseload and status built deeper, over building
  only three features very well.
- **Anand decided:** Accepted: all five, with caseload and status deeper. Their reason: given the
  time constraint, status and caseload have the most visibility in solving this complex problem.
- **Result:** Recorded in `docs/decisions/001-scope.md`. The AI also proposed a list of what
  to leave out, which Anand has not commented on.

## 2026-12-24: Entities and claim lifecycle

- **Asked:** AI was asked how to model motor and property claims, and the claim lifecycle.
- **AI suggested:** One claim with a details part for each type, over two separate claim
  types. Six statuses with waiting and reopening, over four in one direction.
  Reasons: adjusters work from one list, and Waiting shows which claims are stuck.
- **Anand decided:** Accepted both.
- **Result:** Recorded in `docs/decisions/002-one-claim-with-type-details.md` and
  `docs/decisions/003-claim-lifecycle.md`.

## 2026-12-24: Service boundaries

- **Asked:** AI was asked whether the backend should be one service or more than one.
- **AI suggested:** One service divided by business area, over three separate services.
  Reason: network calls between services are not worth their cost for one team and one database.
- **Anand decided:** Accepted.
- **Result:** Recorded in `docs/decisions/004-one-service-by-business-area.md`.

## 2026-12-24: API contract

- **Asked:** AI was asked how status changes are sent and how the claim screen loads.
- **AI suggested:** A dedicated status change request, over a general edit. Separate requests
  for each part of the claim screen, over one large request.
  Reasons: status is the only field adjusters change, and one slow part should not delay the screen.
- **Anand decided:** Accepted both.
- **Result:** Recorded in decisions 005 and 006. The AI drafted the rest of
  `docs/api-contract.md`, including field names, error codes and upload limits, which Anand
  has not reviewed yet.

## 2026-12-24: Anand chose PostgreSQL and disk storage over the AI's advice

- **Asked:** AI was asked to recommend a database and a place for uploaded files.
- **AI suggested:** H2, so reviewers need no setup, and files stored in the database, so a
  file and its record always save together.
- **Anand overrode:** PostgreSQL, because it is already installed locally. Files on disk with
  the path in the table for quick access, and S3 highlighted for production.
- **Result:** Recorded in decisions 007 and 008. The README must now explain PostgreSQL setup,
  and the failure design must cover a file saved without its record.

## 2026-12-24: Screens, frontend data and language

- **Asked:** AI was asked how to rank urgent claims, hold server data, and which language to use.
- **AI suggested:** A time limit for each status, TanStack Query, and TypeScript.
- **Anand decided:** Accepted the time limit and TanStack Query. Overrode TypeScript and chose
  JavaScript, to save time (reason given later, see the entry on task 004). Approved the proposed
  libraries, but questioned why Flyway is needed.
- **Result:** Recorded in decisions 009, 010 and 011. The day limits are the AI's assumptions.

## 2026-12-24: Liability, Flyway, and a change of mind on TanStack Query

- **Asked:** AI was asked why Flyway is needed, and which claims count towards liability.
- **AI suggested:** Keep Flyway, though it is not strictly needed. Count every open claim. Keep
  the estimate read only.
- **Anand decided:** Accepted all three. Reversed their earlier choice of
  TanStack Query, which the AI had recommended, because we don't need it. We use our own code
  with `fetch` and React state.
- **Result:** Decision 010 is replaced by 012. Liability is recorded in 013 and 014. Our own code
  must now handle late replies and reloading.

## 2026-12-24: Synchronous and asynchronous work

- **Asked:** AI was asked what should be synchronous and what should be asynchronous.
- **AI suggested:** Save messages first and deliver them in the background, over delivering
  during the request. Check for replies every 10 seconds, over the server pushing updates.
  Reasons: a slow repairer never blocks the adjuster, and replies take hours, so 10 seconds is fine.
- **Anand decided:** Accepted both.
- **Result:** Recorded in decisions 015 and 016.

## 2026-12-24: Failures

- **Asked:** AI was asked how to handle partial writes, stale data and slow responses.
- **AI suggested:** Save the file before its record, give each message a unique ID, and refuse
  out-of-date status changes. It also proposed time limits and three delivery attempts.
  Reasons: a failure should only waste space, never send a message twice or undo a colleague's work.
- **Anand decided:** Accepted all, including the assumptions.
- **Result:** Recorded in decisions 017, 018 and 019. All nine architecture topics now have a decision.

## 2026-12-24: Architecture approved, work split into tasks

- **Asked:** AI was asked to move on after Anand approved the design and architecture.
- **AI suggested:** 13 small tasks, each for one side. The first three give a working path from
  the database to the screen. Messages come last, so they are cut first if time runs short.
- **Anand decided:** Approved the Architecture stage. The task list is waiting for their review.
- **Result:** The tasks are in `docs/tasks/`. Coding is not approved yet.

## 2026-12-24: Coding approved, with fewer agent steps and no frontend tests

- **Asked:** AI asked how many agents to use on each task, and which frontend test libraries.
- **AI suggested:** The tester agent on six risky tasks only, and Vitest with React Testing Library.
- **Anand decided:** Accepted the tester on risky tasks only. Overrode the test libraries: no
  automated frontend tests (reason given later, see the last entry on frontend testing). Approved the
  Coding stage.
- **Result:** Recorded in decisions 020 and 021. Frontend agents and skills now check by hand.

## 2026-12-24: Task 001, claim tables and sample data

- **Asked:** The developer, tester and reviewer agents were asked to build and check task 001.
- **AI produced:** Seven tables, 30 made-up claims and 7 tests. The tester added 7 more tests.
- **What the AI got wrong:** A comment by the developer agent said sample data could be left out at any
  time. The tester found that this breaks an existing database once a third migration exists. The
  reviewer found that half of the rule matching details to claim type had no test.
- **Result:** The comment was corrected, two tests were added, and all 16 pass. Setup steps were
  added to the README. Waiting for Anand's review. The database does not refuse a claim with no details part.
- **How it was run:** The session started in the root folder, which cannot load the backend agents, so
  general agents followed the backend role files.

## 2026-12-24: Task 001 approved

- **Asked:** Anand was asked to review the tables and sample data.
- **Anand decided:** Approved, after running it on their own database: all tables and scripts ran
  well, and they found no issues.
- **Result:** Task 001 is done. Task 002, the caseload API, is next.

## 2026-12-24: Unknown markets, and how deep to test odd input

- **Asked:** AI asked what should happen when someone filters by a market that does not exist.
- **AI suggested:** Return an empty list for now, over a clear error that needs a fixed list of markets.
- **Anand decided:** Accepted the empty list. Also redirected the AI: do not focus too much on
  vulnerabilities, odd input or unusual characters.
- **Result:** The API contract says so. From task 003, agents focus on the adjuster's main path,
  business rules and the failures in the architecture. Basic input checks stay.

## 2026-12-24: Task 002, caseload API

- **Asked:** The developer, tester and reviewer agents were asked to build and check task 002.
- **AI produced:** `GET /api/claims` with urgency sorting, filters, search and paging, plus the shared
  error format.
- **What the AI got wrong:** The tester found that accented names could be missed in a search. The AI's
  fix for that put the search text inside the SQL, so a failed query would have logged a claimant's
  name. The reviewer caught it before Anand's review.
- **Result:** The text is now sent as a parameter. The AI repeated the failure by hand and the name no
  longer appears in the log; no automated test covers this. All 54 tests pass. Waiting for Anand's review.

## 2026-12-24: Task 002 approved, with feedback on complexity

- **Asked:** Anand was asked to review the caseload API.
- **Anand decided:** Approved, after reviewing each file. Their feedback: some methods, for example in
  `CaseloadQuery.java`, are too complicated. Code should be simple enough for any developer to
  understand.
- **Result:** "Keep code simple" is now a rule in `backend/CLAUDE.md` and `frontend/CLAUDE.md`, which
  every agent must follow. `CaseloadQuery.java` itself is not changed yet.

## 2026-12-24: Simpler caseload query, and the caseload screen design

- **Asked:** AI asked whether to simplify `CaseloadQuery.java`, where the market list comes from, and
  when search runs.
- **AI suggested:** Simplify now, keep the market list in one frontend file, and search on Enter.
- **Anand decided:** Accepted all three, and approved the caseload screen design. This
  followed their earlier feedback that the query was too complicated.
- **Result:** The filters and sorting are now two readable queries in `ClaimRepository.java`, in place of
  builder code. The AI's first two versions of the urgency sort failed the existing tests, and the
  third passes all 54. React code starts with task 003.

## 2026-12-24: Task 003, caseload screen

- **Asked:** The developer and reviewer agents were asked to build and check task 003.
- **AI produced:** The caseload screen with filters, search, sorting, paging, and loading and error
  messages, plus the shared code for calling the API.
- **What the AI got wrong:** The reviewer found that searching again for the same text after a failure
  did nothing. It also found that when a page change fails, the old rows sat under the new page number
  without a warning about it.
- **Result:** Both are fixed and were checked in Chrome. There were no blocking findings. Waiting for
  Anand's review.

## 2026-12-24: Task 003 approved, after Anand's code review improved it

- **Asked:** Anand was asked to review the caseload screen.
- **What the AI got wrong:** It left the hook, helpers and API code loose in the root of `src/`, wrote
  the API path inside the screen, and treated a timeout, a lost connection and an unreadable reply as
  the same error.
- **Anand directed:** Put hooks in their own folder and helpers such as labels and formatting in a
  utilities folder. Handle more error cases and replies better in `api.js`. Take the common API path
  from a constants file.
- **Result:** `src/` now has `hooks/`, `utils/` and `api/`, and paths come from `utils/constants.js`. The
  adjuster now sees why loading failed. The folder rule is in `frontend/CLAUDE.md`, so later tasks
  follow it. Anand reviewed the change and approved the task.

## 2026-12-24: Task 004, claim detail and history API

- **Asked:** The developer and reviewer agents were asked to build and check task 004.
- **AI produced:** One request for a claim and one for its history, plus the single table of allowed
  status moves.
- **What the AI got wrong:** Nothing blocking. The reviewer found a database lookup that could never
  find anything, and a history ordering rule that no test covered.
- **Result:** Both are fixed, and all 67 tests pass. Any claim can be opened by its ID, whoever handles
  it. The AI chose that, and Anand has not confirmed it. Waiting for Anand's review.

## 2026-12-24: Claim screen choices, and who can open a claim

- **Asked:** AI asked whether the claim screen should use one page or tabs, where the reason form goes,
  and whether adjusters can open claims outside their caseload.
- **AI suggested:** One page, the form on the page, and any claim open to anyone while there is no login.
- **Anand decided:** Accepted all three, with their own reasons. Extra tabs with only a few records add
  design overhead. Popups are for warnings, alerts and information, while a form on the page adds value
  to the user journey. Showing all claims to all users is fine for now, with no login needed.
- **Result:** Recorded in `docs/screens/claim.md` and decision 022. The README lists the missing login
  as a known gap.

## 2026-12-24: Task 004 approved, and why JavaScript

- **Asked:** Anand was asked to review the claim detail and history API, and to give their reason for
  choosing JavaScript over the AI's suggestion of TypeScript.
- **Anand decided:** Approved task 004: it covers all the scenarios for claims. On JavaScript, their
  reason is that TypeScript adds safety, but JavaScript avoids extra time and code for types and
  casting, which suits the time limit.
- **Result:** Task 004 is done. The reason is recorded in decision 011.

## 2026-12-24: Why there are no automated frontend tests

- **Asked:** AI asked why Anand chose no automated frontend tests, and drafted a reason for them to
  confirm or change.
- **AI suggested:** With a 5-hour cap, testing time goes into the backend, where the business rules are,
  and the screens are checked by hand.
- **Anand decided:** Confirmed that reason, and added that they will test every frontend task by hand
  themselves.
- **Result:** Recorded in decision 021. Anand's own test comes after the agents' browser checks.

## 2026-12-24: Task 005, claim screen

- **Asked:** The developer and reviewer agents were asked to build and check task 005.
- **AI produced:** The claim screen, with the claim and its history loading separately.
- **What the AI got wrong:** Nothing blocking. The reviewer found that a failed refresh of the claim also
  made fresh history look out of date, and that the page had no main heading until the claim loaded.
- **Result:** Both are fixed and were checked in Chrome. The reviewer also suggested showing the claim
  number in the browser tab. It is not in the design, so it was left out. Waiting for Anand's manual
  test and review.

## 2026-12-24: Task 005 approved after Anand's manual test

- **Asked:** Anand was asked to test the claim screen by hand and review it.
- **Anand decided:** Approved. All their manual test cases passed, and they went through every file
  changed for the task, and saw the claim detail and history endpoints behind the screen.
- **Result:** Task 005 is done. Task 006, the status change API, is next, with all three agents.

## 2026-12-24: Task 006, status change API

- **Asked:** The developer, tester and reviewer agents were asked to build and check task 006.
- **AI produced:** One request that changes a claim's status. The status and its history line are saved
  together, and a change based on old data is refused.
- **What the AI got wrong:** The developer agent's first test for a failure halfway also passed with the
  transaction removed, so it proved nothing. The agent found this by breaking the code on purpose, and
  made the test stricter. The tester found no defects, but found two rules that no test protected. The
  reviewer found repeated code in the error handling and one message written for developers.
- **Result:** All are fixed, and all 88 tests pass. The tester also ran 60 races between changes in the
  running app, and exactly one was saved each time. The AI chose to save a reason even when it is not
  needed, and to set no length limit. Waiting for Anand's review.

## 2026-12-24: Task 006 approved

- **Asked:** Anand was asked to review the status change API.
- **Anand decided:** Reviewed the endpoint and said it looks good. They asked where the buttons are on the
  screen, so that they can check the status rules there.
- **Result:** Task 006 is done. The buttons are task 007, which is next. Whether to limit the length of a
  reason is still open.

## 2026-12-24: No reasons for status changes

- **Asked:** AI asked whether to save a reason that is not required, and whether to limit its length.
- **AI suggested:** Yes to both.
- **Anand decided:** Agreed with both ideas, but went further and cut reasons from this version. Their
  reason: they are not needed in the current scope, and would mean building a form.
- **Result:** Reject and Reopen are now one click, and the backend no longer requires a reason. This
  undoes part of tasks 006 and 007 and of the approved claim screen. It is recorded in decision 023, and
  the README lists it as a known gap. No length limit was added, because the screen sends no reason.

## 2026-12-24: Task 007, status buttons, tested by Anand

- **Asked:** The developer, tester and reviewer agents were asked to build and check task 007.
- **AI produced:** One button for each move the backend allows, with a clear message for every outcome.
- **What the AI got wrong:** A quick double click on Resume review also approved the claim, because the
  Approve button appeared in the same place. The developer agent found and fixed this. The tester then
  found that a slow triple click still did it.
- **Anand decided:** Tested the whole status cycle by hand, and all of it passed. They had seen some of
  the review findings themselves. They chose to fix only the readability point, and to skip the other
  four as not needed in this scope.
- **Result:** That point is fixed. The AI also raised the wait after a click to 0.8 seconds for the
  triple click. The skipped points that affect adjusters are listed in the task file.

## 2026-12-24: Task 008, liability summary API

- **Asked:** The developer and reviewer agents were asked to build and check task 008.
- **AI produced:** One INR total for the caseload, the approved part, and the number of open claims. It
  uses the same rule as the caseload, so the two cannot disagree.
- **What the AI got wrong:** Nothing blocking. The reviewer found that the contract did not say which
  claims count as open, and that a test still expected the old rule about reasons.
- **Result:** Both are fixed. Waiting for Anand's review.

## 2026-12-24: Tasks 007 and 008 approved, and documents left out

- **Asked:** Anand was asked to approve both tasks, and to choose between building documents only or
  documents and messages in the time left.
- **AI suggested:** Documents only, because they show how a half-finished save is handled.
- **Anand decided:** Approved both tasks after checking all the files and testing by hand. Overrode the
  AI on scope: skip document upload, because time is very limited and the next part, messages, is more
  important. Keep documents in the architecture and design.
- **Result:** Recorded in decision 024. Tasks 010 and 011 are marked as designed but not built, and the
  README lists the gap. Task 012, messages, is next.

## 2026-12-24: Task 009, liability total on the caseload

- **Asked:** The developer and reviewer agents were asked to build and check task 009.
- **AI produced:** One line above the filters with the total for the whole caseload and the approved
  part. It loads separately, so the claims still work if it fails.
- **What the AI got wrong:** Nothing blocking. The reviewer found that the design did not say what
  happens when the total fails, and that its Try again button worked differently from the others.
- **Result:** Both are fixed. Waiting for Anand's manual test and review.

## 2026-12-24: Messages design approved

- **Asked:** AI drafted how messages look on the claim screen, and asked Anand to approve it.
- **AI suggested:** A repairer list, a message box and the conversation, all below the history.
- **Anand decided:** Approved without changes. Their reason: it is simple and solid, with nothing
  challenging to discuss.
- **Result:** Task 013 starts once the messages API is ready.

## 2026-12-24: Task 009 approved

- **Asked:** Anand was asked to test and approve the liability total on the caseload.
- **Anand decided:** Approved after testing it by hand.
- **Result:** Task 009 is done. Anand asked to start task 013, messages on the claim screen. It is built
  against the agreed API contract while the messages API is still being finished.

## 2026-12-24: When the simulated reply arrives

- **Asked:** The API saves the simulated reply at the moment of delivery, while the design said a few
  seconds later. AI asked which one to keep.
- **AI suggested:** Keep the simpler code and correct the design, because the adjuster still sees the
  reply a few seconds after sending.
- **Anand decided:** Accepted.
- **Result:** Section 8 of the architecture is corrected.

## 2026-12-24: Tasks 012 and 013, messages

- **Asked:** The developer, tester and reviewer agents were asked to build and check the messages API, and
  the developer and reviewer agents the messages screen.
- **AI produced:** Messages that are saved at once and delivered in the background, a simulated repairer
  that replies, and a conversation on the claim screen that updates by itself.
- **What the AI got wrong:** Nothing blocking in the two reviews. They found that a server error did not
  say the message was not sent, that "Loading messages..." kept coming back while the backend was down,
  that two input checks had no test, and that one comment promised too much about replacing the simulator.
- **Choices Anand has not reviewed yet:** no repairer is chosen at first, repairers of both trades are
  listed for every claim, and closed claims can still be messaged.
- **Result:** The findings above are fixed. The tester stopped the running app with messages still waiting,
  and all were delivered once after a restart. It found no defects. Waiting for Anand's manual test and
  review.

## 2026-12-24: Tasks 012 and 013 approved

- **Asked:** Anand was asked to test and approve messages, and to decide on three open choices.
- **AI suggested:** Change the history line from "Message sent to" to "Message to", because it also shows
  for messages that later fail. Keep the other two: no repairer chosen at first with both trades listed,
  and closed claims can be messaged.
- **Anand decided:** Approved both tasks as fine for the scope, with no further changes. The history
  wording stays, and so do the other two choices.
- **Result:** The history wording is listed in the README as a known gap. The build is finished, and the
  README and the walkthrough come next.

## 2026-12-24: Anand's reflection on working with AI

Anand's own view, with the wording tidied by the AI. The AI suggested the point about cost, from earlier
entries, and Anand agreed:

- **Pace:** it saved time and improved productivity.
- **Quality:** it helped to find edge cases and more business use cases.
- **Design:** it helped to work out the best possible architecture for the problem, along with the
  trade-offs that came with each choice.
- **Cost:** it also took time to correct. It started coding before there was a plan, and its caseload
  query was too complicated and had to be simplified.

The entries above show where the AI was wrong or overruled.

## 2026-12-24: No more features, show how AI was directed

- **Asked:** After the build, Anand asked whether the business rules were strong enough.
- **AI suggested:** Add a required reason for Reject and Reopen, but only if changes this late are allowed.
  It also found a gap that was not listed: an approved claim can be closed with money still unpaid.
- **Anand decided:** No more code. What is built is enough for the time given. Use the documents to show how
  the agents, approvals and decisions worked, and how long it took.
- **Result:** The README has the time spent, each agent's role and Anand's part in every step. Decision 025
  records the approach, and the new gap is in the README.
