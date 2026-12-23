# Screen: Caseload

**Status:** approved by Anand on 2026-12-24.

**The question it answers:** what needs me first?

Address: `/`. Used by tasks 003 and 009.

## What the adjuster sees, most important first

1. Which claims are overdue, and by how long
2. Which claims are due next
3. Who and what each claim is about, and its status
4. How much each claim may still cost

## What they can do

- Filter by status, type and market, and search by claim number or claimant name
- Sort by most urgent (default) or newest
- Move between pages, and refresh the list
- Open a claim, once task 005 adds the claim screen

## Layout

```
Claims Workbench
--------------------------------------------------------------------------------
Outstanding, whole caseload:  INR 48,200.00 (approved INR 12,500.00)         [task 009]

Search [ claim number or claimant ] [Search]
Status [All v]  Type [All v]  Market [All v]  Sort [Most urgent v]  [Clear filters]

30 claims                                            Updated 09:30  [Refresh]

Due                 Claim     Claimant        Type      Market    Status     Outstanding
Overdue by 9 days   CLM-0016  Skyler Sample   Property  Market 4  Waiting    INR 31,400.00
Due in 2 days       CLM-0021  Sample Name     Motor     Market 1  In review  INR 1,250.00
No due date         CLM-0030  Sample Name     Motor     Market 2  Closed     INR 0.00

                       [Previous]  Page 1 of 2  [Next]
```

## Details

- **Due:** the API says whether a claim is overdue. The page only turns `dueAt` into words:
  "Overdue by 9 days", "Overdue by less than a day", "Due in 2 days", "Due in less than a day" or
  "No due date". Overdue is also bold and coloured, but the words carry the meaning.
- **Status, type and market** are shown as readable words, not codes.
- **Money** shows INR on every row.
- **Dropdowns** apply at once. **Search** applies on Enter or the Search button.
- **The page address** holds the filters, sort and page number, so Back and refresh keep them.
  Changing a filter or the sort goes back to page 1.
- **Keyboard:** every control has a label and is reached in reading order. The table is a real table
  with column headings.

## States

| State | What the adjuster sees |
|---|---|
| First load | "Loading claims..." |
| Loading again | The current rows stay, with "Updating..." |
| Loaded | The table, the total and the time it was updated |
| No match | "No claims match these filters." and Clear filters |
| No claims at all | "You have no claims." |
| Error or no answer in 10 seconds | "We could not load your claims.", then the reason: the API's message, no connection, no answer in time, or a problem on our side. Then Try again. Rows already shown stay, marked as possibly out of date |
| The total fails to load | "We could not load the outstanding total.", the reason and Try again, in place of the total. The claims still work |
| Filters in the address are not valid | The API's message and Clear filters |

## If data changes while the page is open

The list does not update by itself. It shows when it was last updated, has a Refresh button, and
loads again each time the adjuster returns to it.

A late reply to an old filter is ignored, so it can never replace newer results.

## API used

- `GET /claims`: all item fields except `statusSince`, plus `page`, `size` and `totalItems`
- `GET /liability-summary`, in task 009

The market list is not in the API. It is kept in one frontend file, `MARKET_1` to `MARKET_6`, until
Anand settles the names (**assumption**).
