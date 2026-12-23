---
name: plan-architecture
description: Plan the architecture for the whole app with Anand. Use before any task is split or any code is written.
disable-model-invocation: true
---

Plan the architecture with Anand. Write documents only, no code.

1. Read `docs/approvals.md`. Stop if Project setup is not approved.
2. Cover these topics one at a time:
   - what an adjuster needs to do, and what we leave out
   - main entities and the claim lifecycle
   - service boundaries
   - API contract between frontend and backend
   - database
   - screens and how the frontend holds data
   - outstanding liability exposure
   - what is synchronous and what is asynchronous
   - failures: partial writes, stale data, slow responses
3. For each real choice, give two options, the trade-off and your recommendation.
   Wait for Anand's decision.
4. Record the result in `docs/architecture.md`. Put each major choice in
   `docs/decisions/NNN-title.md` with context, options, decision and consequences.
5. Put the agreed API in `docs/api-contract.md`.

Done when every topic has a decision by Anand and they approve the Architecture stage.
