---
name: be-review
description: Review a backend change before Anand sees it.
argument-hint: "[task number]"
---

Review backend task: $ARGUMENTS. Do not edit files.

1. Read the task, then the diff.
2. Check each point:
   - does what the task says, and nothing extra
   - matches `../docs/api-contract.md`, including errors
   - business rules are outside controllers
   - a failure halfway cannot leave half-saved data
   - an out-of-date update is refused, not silently overwritten
   - money is `BigDecimal`, all money is INR
   - uploads are checked for size, type and file name
   - no secrets, and no personal data in logs
   - tests would fail if the behaviour broke
3. Run `mvn test`.

Report "Pass" or "Changes needed". List each finding with file, line, what goes wrong, and
whether it is blocking.
