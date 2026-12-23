# 006: The claim screen loads its parts separately

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The claim screen shows the claim, its history, documents and messages.

## Options

- **A. A request for each part.** The claim still appears if messages are slow or fail, but
  there are four requests and four loading states.
- **B. One request for everything.** Simpler to load, but one slow part delays the screen.

## Decision

Option A. Anand accepted the AI's recommendation: one slow part should not delay the whole screen,
and option B would make `claim` depend on `document` and `message`, against decision 004.

## Consequences

- Each part of the screen shows its own loading, empty and error state.
- After a change, the frontend must refresh every part affected. For example, sending a
  message also adds a history line.
