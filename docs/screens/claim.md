# Screen: Claim

**Status:** open choices decided by Anand on 2026-12-24.

**The question it answers:** what is going on with this claim, and what can I do next?

Address: `/claims/{id}`. Built in steps: task 005 (claim and history), 007 (change status),
011 (documents) and 013 (messages).

## What the adjuster sees, most important first

1. The status, and when it is due
2. The next steps they can take
3. How much the claim may still cost
4. What happened, who is claiming, and the policy
5. The history, documents and messages

## What they can do

- Go back to the caseload, with the same filters and page
- Refresh the claim
- Move the claim to its next status (task 007)
- Add and download documents (task 011)
- Send a message to a repairer (task 013)

## Layout

One page with sections, and no tabs.

```
Claims Workbench
--------------------------------------------------------------------------------
< Back to caseload

CLM-0009  Jamie Testcase                             Updated 09:30  [Refresh]
In review   Overdue by 7 days   Motor   Market 4

Next step:  [Approve]  [Reject]  [Mark as waiting]                    [task 007]

Outstanding INR 14,200.00     Estimated INR 14,200.00     Paid INR 0.00

Incident                                  Claimant
8 Dec 2026                                Jamie Testcase
Front of the car damaged by a deer.       jamie.testcase@example.com
                                          000-000-0009
Vehicle                                   Policy
SAMPLE-09, Sample Van                     POL-0009
                                          23 Jun 2026 to 22 Jun 2027

History
11 Dec 2026, 20:50   Moved from New to In review      Sample Adjuster
10 Dec 2026, 20:50   Claim received                   System

Documents                                                             [task 011]
Messages                                                              [task 013]
```

On a narrow screen, the two columns become one.

## Details

- **Status, type, market, due date and money** look the same as on the caseload.
- **Vehicle** shows on motor claims: registration and model. **Property** shows on property claims:
  address and type of damage.
- **Amounts** are read-only.
- **History** is newest first. A reason, when there is one, shows under its line.
- **Times** are shown in the adjuster's own time zone.
- **Back to caseload** returns to the list as they left it. If they opened the claim from a direct
  link, it goes to the full caseload.
- **From the caseload:** the claim number is the link that opens this screen.

## Changing the status (task 007)

- There is one button for each move in `allowedMoves`. The page never works out the moves itself.

| Move to | Button |
|---|---|
| In review, from New | Start review |
| In review, from Waiting | Resume review |
| In review, from Closed | Reopen |
| Waiting | Mark as waiting |
| Approved | Approve |
| Rejected | Reject |
| Closed | Close claim |

- Every move is sent at once. No reason is asked for
  ([decision 023](../decisions/023-no-reasons-for-now.md)).
- The buttons are disabled while a change is being sent, so a double click sends one request.
- Afterwards, the claim and its history load again.

## Messages (task 013)

**Status:** approved by Anand on 2026-12-24. The section sits below the history.

```
Messages
Repairer [ Sample Garage v ]
Message  [                                             ]
         [                                             ]   [Send]

You to Sample Garage              24 Dec 2026, 10:05   Sent
Can you send an estimate?

Sample Garage (simulated reply)   24 Dec 2026, 10:05
Thank you. We will look at this claim.
```

- **Order:** oldest first, so it reads like a conversation.
- **Sending, Sent and Failed** are shown in words. A failed message says "Failed. The repairer did not
  get this message. You can send it again as a new message."
- **New replies** appear without a page refresh. The page asks every 10 seconds, and stops when the
  adjuster leaves the claim.
- **Simulated replies** are always marked as simulated.
- **Send** is disabled while a message is being sent. The box empties only after the message is saved.
- No repairer is chosen at first, so a message never goes to the wrong one by accident. Without a choice,
  the page says "Choose a repairer."
- An empty message is not sent. The page says "Write a message." by the box.

| State | What the adjuster sees |
|---|---|
| Loading | "Loading messages..." |
| No messages | "No messages yet." |
| Messages fail to load | "We could not load the messages.", the reason and Try again. Messages already shown stay |
| Repairers fail to load | "We could not load the repairers." and Try again. The thread still shows |
| Send fails | The API's message. After a server error, it starts with "This was not sent." The text stays |
| No answer to a send | "We could not confirm this was sent. Send it again: it will not be sent twice." The text stays |

## States

The claim and its history load separately, so one can fail without hiding the other.

| State | What the adjuster sees |
|---|---|
| First load | "Loading claim..." and, in its section, "Loading history..." |
| Loading again | What is on the page stays, with "Updating..." |
| Loaded | The layout above |
| No history | "Nothing has happened on this claim yet." |
| Claim does not exist | The API's message and a link to the caseload. No Try again, and no history section |
| Claim fails to load | "We could not load this claim.", the reason and Try again. If it was already shown, it stays, marked as possibly out of date |
| History fails to load | The claim stays. The history section says "We could not load the history.", the reason and Try again |

## If the claim changed since it was opened

The page does not update the claim by itself. It shows when it was last updated and has a Refresh button.

When a status change is sent (task 007):

| What happened | What the adjuster sees |
|---|---|
| Someone changed the claim first | The API's message. The newer claim is loaded, and nothing is saved |
| The move is no longer allowed | The API's message, and the claim loads again |
| No answer in 10 seconds | "We could not confirm this was saved." The claim loads again |

## API used

- `GET /claims/{id}`: all fields. `version` is not shown, but is sent with a status change
- `GET /claims/{id}/events`: all fields except `type`
- `POST /claims/{id}/status-changes`, in task 007
- Messages in task 013. Documents in task 011, which is not built yet
  ([decision 024](../decisions/024-documents-designed-not-built.md))

Nothing is missing from the contract.

## Choices made by Anand

- **One page, no tabs.** Extra tabs holding only a few records would add design overhead.
- **Forms are part of the page, not popups.** Popups are for warnings, alerts and information. A form
  on the page adds value to the user journey. The reason form itself is left out for now.
