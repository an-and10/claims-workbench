# 022: All claims are open to all users

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

The brief leaves login and roles open. We had to choose what happens when someone opens a claim that
another adjuster handles.

## Options

- **A. Anyone can open any claim.** Simple, but there is no privacy between adjusters.
- **B. Show "not found" for other adjusters' claims.** Closer to real use, but means little without a
  login that proves who is asking.

## Decision

Option A. Anand's reason: it is fine for now to show all claims to all users, and no login is needed.

## Consequences

- Before real use, the app needs login and a check on who may see each claim. The README lists this as
  a known gap.
