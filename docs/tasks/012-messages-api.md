# 012: Messages API and background delivery

- **Side:** backend
- **Depends on:** 004
- **Status:** In progress

## Goal

A message to a repairer is saved at once and delivered in the background.

## In scope

- Repairer and message tables, with sample repairers
- `GET /repairers`, and the endpoints to read and send messages
- `requestId` check, so a retry never sends twice
- Background delivery every 5 seconds, with up to 3 attempts
- A simulated repairer that replies, and one sample repairer that always fails, to show the Failed status

## Out of scope

- Real email or SMS
- A repairer login

## Read first

- `../api-contract.md`: messages and `GET /repairers`
- `../architecture.md`, sections 8 and 9
- Decisions 015 and 018

## Done when

- [ ] Sending returns at once with `SENDING`, and later reads show `SENT` and a simulated reply
- [ ] A test shows the same `requestId` twice saves one message
- [ ] A test shows a message is `FAILED` after 3 attempts
- [ ] A test shows a message saved before a restart is still delivered
- [ ] The message and its history line are saved together or not at all
- [ ] Reviewer agent has no open blocking findings
