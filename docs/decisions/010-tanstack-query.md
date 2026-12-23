# 010: TanStack Query for server data

- **Date:** 2026-12-24
- **Decided by:** Anand
- **Status:** replaced the same day by [decision 012](012-own-data-loading.md)

## Context

The claim screen loads four parts separately (decision 006), and a change must refresh
several of them.

## Options

- **A. TanStack Query.** Handles loading, errors, caching and refreshing, but is one more
  library to learn and explain.
- **B. Our own code with `fetch` and React state.** No dependency, but we write and test
  that behaviour ourselves.

## Decision

Option A. Anand gave no reason. The AI recommended it because of the four separate loads.

## Consequences

- No separate store for server data. Filters live in the page address, form text in the form.
- After each change, we must name which data to refresh.
