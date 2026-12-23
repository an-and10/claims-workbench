# 007: PostgreSQL as the database

- **Date:** 2026-12-24
- **Decided by:** Anand, against the AI's recommendation

## Context

The data is strongly linked, and a status change must save together with its history line,
so a relational database fits. The app must run locally.

## Options

- **A. H2, saved to a local file.** Nothing to install, but it is not a production database
  and its SQL may behave differently from one.
- **B. PostgreSQL.** Close to production, but anyone running the app needs it installed.

## Decision

Option B. Anand's reason: PostgreSQL is already installed on their machine.
The AI had recommended H2 so that reviewers could start the app with no setup.

## Consequences

- We develop on the same kind of database we would use in production.
- The panel needs PostgreSQL to run the app, so the README must give exact setup steps.
- Database tests also need PostgreSQL.
