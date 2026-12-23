# Backend

Java 21 and Spring Boot, built with Maven. The approval gate in `../CLAUDE.md` applies.

The package structure, database and service boundaries are in `../docs/architecture.md`, with
the reasons in `../docs/decisions/`. Follow them. If something is missing there, ask Anand.

## Rules for all backend work

- Follow `../docs/api-contract.md` exactly. Never return a database entity from an endpoint.
- Keep business rules out of controllers.
- Use `BigDecimal` with a currency for money. Never add amounts in different currencies.
- Return errors in one consistent format, with a message an adjuster can understand.
- Check input at the API edge. Never log personal data about a claimant.
- Keep code simple enough for any developer to follow: short methods, plain names, and no clever
  shortcuts. If a simpler version does the job, use it.
- Ask before adding a dependency to `pom.xml`.

## Commands (once there is code)

- Run: `mvn spring-boot:run`
- Test: `mvn test`
