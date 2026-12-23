# 023: No reasons for status changes, for now

- **Date:** 2026-12-24
- **Decided by:** Anand. Changes part of [decision 003](003-claim-lifecycle.md)

## Context

Rejecting and reopening a claim needed a reason, so the claim screen needed a form to type it in.

## Options

- **A. Keep the required reason.** The history explains why a claim was rejected or reopened, but the
  screen needs a form with its own errors.
- **B. No reason for now.** Every move is one click, but the history does not say why.

## Decision

Option B. Anand's reason: it is not needed in the current scope, and it would mean building a form.

## Consequences

- One click rejects a claim. A mistake is undone by closing and then reopening it.
- The API still accepts an optional reason and saves it, so a form can be added later without changing
  the database.
- The README lists this as a known gap. For real use, a rejection should have a reason.
