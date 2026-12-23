---
name: fe-design-screen
description: Design one screen or user flow for claims adjusters, as a document.
argument-hint: "[screen, for example caseload]"
---

Design the screen: $ARGUMENTS

1. Write the one question this screen answers for an adjuster.
2. List what they need to see, most important first, and what they can do from here.
3. Sketch the layout in plain text.
4. Describe the loading, empty, error and loaded states.
5. Say what happens if the claim changed since it was opened.
6. List the API endpoints and fields it uses. Note anything missing from the contract.
7. Save it in `../docs/screens/<screen>.md`.

Done when a developer could build the screen without guessing, and open choices are listed
for Anand.
