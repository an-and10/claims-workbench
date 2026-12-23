# 018: Each message carries a unique ID from the page

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

If a reply is lost, the adjuster may press Send again.

## Options

- **A. A unique ID from the page.** If it arrives again, the backend returns the saved message.
  Adds one field and one database rule.
- **B. Only disable the Send button.** Simpler, but does not cover a retry after a lost reply.

## Decision

Option A. Anand accepted the AI's recommendation: it covers a retry after a lost reply. The button
is also disabled while sending.

## Consequences

- The page must keep the same ID when retrying, and use a new one for a new message.
- Status changes do not need this, because the claim version blocks a repeat.
