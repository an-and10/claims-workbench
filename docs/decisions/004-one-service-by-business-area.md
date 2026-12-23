# 004: One backend service, divided by business area

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The brief asks whether the backend is one service or more than one. It must run locally
and be built in a few hours.

## Options

- **A. One service, divided inside by business area.** One thing to run, and a message and
  its history line can be saved together. Areas cannot be scaled or released separately.
- **B. Separate services for claims, documents and messaging.** Each can be scaled and
  released alone, but calls between them can half-succeed, and there are three apps to run.

## Decision

Option A. Anand gave no reason. The AI recommended it because one team, one database and a
short time limit do not justify the cost of network calls between services.

## Consequences

- The areas are kept apart by package rules, which reviewers must check.
- A fault in one area can affect the others.
- We would revisit this if documents needed heavy work such as virus scanning, or messaging
  connected to many repairer systems. Those would be split out first.
