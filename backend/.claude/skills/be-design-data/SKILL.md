---
name: be-design-data
description: Design or change the backend data model and claim lifecycle, as a document.
argument-hint: "[area, for example claims or documents]"
---

Design the data model for: $ARGUMENTS

1. Read the brief summary in `../CLAUDE.md` and anything already in `../docs/architecture.md`.
2. List the entities, what each one means, and how they relate.
3. List the claim statuses, the allowed moves between them, and who or what triggers each move.
4. State the rules the database must protect, such as unique values and required links.
5. Say how two people editing the same claim is detected.
6. Say how outstanding liability is worked out, and from which fields.
7. Add an entity diagram and a status diagram in Mermaid to `../docs/architecture.md`.

Done when every adjuster action has the data it needs, and open choices are listed for Anand.
