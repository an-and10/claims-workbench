# 012: Our own data loading code, without TanStack Query

- **Date:** 2026-12-24
- **Decided by:** Anand. Replaces [decision 010](010-tanstack-query.md)

## Context

Anand first accepted TanStack Query, then changed the decision during planning.

## Options

- **A. TanStack Query.** Handles loading, errors, caching and refreshing, but is one more
  library to learn and explain.
- **B. Our own code with `fetch` and React state.** No dependency, but we write and test
  that behaviour ourselves.

## Decision

Option B. Anand's reason: we don't need the library.

## Consequences

- We write one small shared piece of code for loading, errors and reloading.
- It must ignore a late reply to an old request. Otherwise, changing filters quickly could show
  the wrong results.
- There is no caching: returning to the caseload loads it again. That is slower, but fresh.
- We would revisit this if more screens needed to share the same data.
