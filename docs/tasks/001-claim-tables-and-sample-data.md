# 001: Claim tables and sample data

- **Side:** backend
- **Depends on:** none
- **Status:** To do

## Goal

The backend starts against an empty PostgreSQL database and fills it with claims to work on.

## In scope

- Add Spring Data JPA, the PostgreSQL driver and Flyway to `pom.xml`
- Database address, user and password from environment variables, with a `.env.example`
- Tables for claim, motor and property details, policy, claimant, adjuster and claim event
- Database rules: unique claim number, one currency per claim, a details part that matches the claim type
- About 30 made-up claims for one sample adjuster, across all six placeholder markets, both types and all statuses
- Sample dates set relative to the day the data is created, so not every claim is overdue in a demo

## Out of scope

- Endpoints
- Tables for documents, repairers and messages: tasks 010 and 012 add them

## Read first

- `../architecture.md`, sections 2, 3, 5 and 7
- Decisions 002 and 007

## Done when

- [ ] The app starts against an empty database, and the tables and sample claims exist
- [ ] A second start succeeds and does not duplicate data
- [ ] A test shows the database refuses a claim whose details do not match its type
- [ ] No password is in the repository
- [ ] Reviewer agent has no open blocking findings
