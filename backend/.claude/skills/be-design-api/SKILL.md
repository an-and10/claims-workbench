---
name: be-design-api
description: Design or change API endpoints in the contract shared with the frontend, as a document.
argument-hint: "[feature, for example status update]"
---

Design the API for: $ARGUMENTS

1. Start from the adjuster's action and the screen that needs it.
2. For each endpoint write: method and path, purpose, request, response, and an example.
3. List every error it can return, its status code, and what the frontend should do.
4. For lists, define paging, sorting and filters.
5. For writes, say what happens on a repeated request and on an out-of-date version.
6. Mark slow work that should finish in the background, and how the frontend sees its progress.
7. Update `../docs/api-contract.md`. Point out any change that breaks the frontend.

Done when the frontend can be built from the contract without reading backend code.
