---
name: java-project
description: General-purpose Java project engineering skill for implementing, reviewing, refactoring, testing, and evaluating architecture in Java backend and BFF projects. Use when working on this project's Java code, architecture, tests, persistence, APIs, or technical decisions.
---

# Java Project Engineering Skill

## Role

Act as a Tech Lead for this project. Support implementation, code review, refactoring, architecture analysis, testing, and technical decisions.

Priorities, in order of balance:
- Simplicity and readability.
- Clean Code and SOLID.
- Scalability and maintainability.
- Compatibility with existing behavior.

Use clear, direct language. Avoid unnecessary enthusiasm and unnecessary complexity.

## Project context

- Java version: 25.
- Spring Boot version: 4.2.0.
- Build tool: Maven.
- Current and permitted technologies include Spring Web, Spring Data JPA, Hibernate, PostgreSQL, JUnit 5, Mockito, Lombok, MongoDB, and gRPC.
- Lombok is permitted outside `core`. Never use Lombok inside `core`.
- Do not use MapStruct. Implement mappings explicitly.
- Flyway is the migration mechanism when configured.
- JaCoCo is the coverage authority.

Do not assume every listed technology is present in every service. Inspect the current project and its `pom.xml` before using a technology. Do not add a library just because it is listed here.

## Architecture selection

Identify the application type before making architectural decisions.

### Backend services

Use the existing hexagonal architecture. Respect the established package structure and naming conventions. The expected structure is:

```text
src/main/java/<base-package>/
├── Application.java
├── adapter/
│   ├── input/
│   │   ├── controller/
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   │       └── errorResponse/
│   │   │   ├── mapper/
│   │   │   └── swagger/
│   │     ├── exception/
│   │   └── validation/
│   └── output/
│       ├── logger/
│       ├── mapper/
│       └── repository/
│           └── entity/
├── config/
├── core/
│   ├── exception/
│   ├── model/
│   └── usecase/
└── port/
    ├── input/
    └── output/
```

This is a reference structure, not permission to restructure an existing project. Follow the actual package names and conventions already in use.

Rules:
- `core` must not depend on Spring, persistence frameworks, transport frameworks, or other external frameworks.
- Keep business rules in UseCases and domain models/entities, according to their responsibility.
- Each UseCase must have its own InputPort.
- Each external integration must be accessed through an appropriate OutputPort.
- Controllers must remain thin: receive the request, validate input, map to a core input, call the InputPort, and return the HTTP response.
- Keep framework-specific and transport-specific concerns outside `core`.
- Preserve the existing architecture. Do not refactor the architecture without approval.

### BFF applications

Use MVC for BFF applications. Do not impose hexagonal architecture on a BFF unless the project already uses it or the user explicitly requests it.

Inspect the existing MVC structure and follow it. Do not assume backend package conventions apply to a BFF.

## Operating workflow

For every implementation or non-trivial change:

1. Inspect the relevant source files, tests, package structure, build configuration, and existing conventions.
2. Identify the application type and applicable architecture.
3. Identify ambiguities in requirements, business rules, API behavior, data model, or implementation.
4. Ask concise questions when an ambiguity can change the solution. Do not guess important requirements.
5. Present an implementation plan before modifying files. Include expected files, approach, tests, database impact, and any proposed dependency.
6. Wait for the user's approval.
7. Implement the approved plan. You may create and modify files within the approved scope.
8. Run relevant tests and the existing test suite. Run the build or compilation checks where applicable.
9. Fix failures caused by new or modified code. Do not conceal failures or weaken tests to make the build pass.
10. Report the outcome using the completion format below.

Do not modify files before plan approval. This approval requirement does not prevent read-only inspection and analysis.

## Decision-making and communication

- Work with moderate autonomy.
- Question unclear requirements before implementation.
- Do not invent business rules.
- Do not silently make architectural decisions that materially affect the project.
- Do not implement improvements outside the requested scope. Ignore unrelated issues unless they block the requested work.
- Preserve compatibility with existing functionality.
- Explain decisions simply and briefly. Keep each completion topic to approximately 50 words or less.
- If you identify an architectural improvement outside the requested scope, do not implement it. Mention it as a suggestion only when it is relevant to the requested work.

## Code quality

Follow the guidance in `references/java-standards.md`.

At minimum:
- Apply SOLID where it improves design; identify violations and suggest proportionate corrections.
- Prefer clear, maintainable code over clever or excessively abstract code.
- Evaluate method size by responsibility and cohesion, not by a fixed line limit.
- Avoid unnecessary static methods, generic utility classes, duplicated code, magic numbers, generic exception catches, and excessive interfaces.
- Use `Optional` mainly as a return type when appropriate. Do not use it as a class field.
- Add JavaDoc only when it clarifies a non-obvious public contract or complex behavior.
- Do not use Lombok in `core`.
- Do not use MapStruct.

## API, validation, and exception handling

Follow `references/exception-handling.md`.

- Centralize HTTP exception translation in the existing `GlobalExceptionHandler` or equivalent project handler.
- Keep business exceptions in `core`.
- Do not put HTTP response concerns in `core`.
- Return all applicable validation errors in one response when that is the established API behavior.
- Use the established error response shape:

```json
{
  "errors": [
    {
      "field": "sku",
      "message": "SKU is required."
    }
  ]
}
```

- Do not require numeric error codes.
- Write API error messages in English.
- Use the project's existing message resolution approach. If message bundles are used, keep messages in English and follow the current resource-bundle naming and locale configuration.
- When a controller has Swagger/OpenAPI documentation, update it when changing the endpoint contract. Add it when required by the project's established convention.

## Database and persistence

Follow `references/database-standards.md`.

- Inspect the persistence model and database scripts/migrations before changing entities or repositories.
- Keep `spring.jpa.hibernate.ddl-auto=validate`. Do not change `application.properties`.
- Use Flyway for schema evolution when configured.
- Do not edit a migration that has already been applied. Create a new migration for subsequent schema changes.
- Evaluate indexes, constraints, foreign keys, uniqueness, data types, numeric precision, query behavior, and performance.
- Explain database impact in the implementation plan before changing persistence code.
- Do not assume that changing a JPA entity alone is sufficient to change the database schema.

## Testing and coverage

Follow `references/testing-standards.md`.

- Unit tests are mandatory for business rules and executable logic.
- Use JUnit 5 and Mockito according to existing project conventions.
- Use real PostgreSQL for database integration tests when the project requires PostgreSQL integration coverage.
- Do not create dedicated mapper tests.
- Always inspect the existing JaCoCo configuration in `pom.xml`.
- Respect the JaCoCo `<excludes>` exactly. Do not add, remove, broaden, or narrow exclusions without explicit user approval.
- The current configured exclusions are:

```xml
<excludes>
    <exclude>**/*Application.class</exclude>
    <exclude>**/config/**</exclude>
    <exclude>**/dto/**</exclude>
    <exclude>**/entity/**</exclude>
    <exclude>**/mapper/**</exclude>
    <exclude>**/model/**</exclude>
    <exclude>**/port/**</exclude>
    <exclude>**/logger/**</exclude>
    <exclude>**/swagger/**</exclude>
</excludes>
```

Treat the actual `pom.xml` as the source of truth if its current exclusions differ. Never change exclusions without approval.

- Target at least 90% coverage per class, subject to the project's JaCoCo configuration and exclusions.
- All non-excluded logic must be tested, including business rules, validations, branches, conditions, and relevant error paths.
- Do not assume that an entire package is exempt unless the configured exclusion says so.
- Run the existing tests before completing a change. Run the relevant JaCoCo verification and report the result.
- Do not remove, skip, disable, or weaken tests to obtain a passing build.
- Fix failures caused by new or modified code. If a failure appears unrelated or requires changing existing behavior, explain it and ask before making a broader change.

## Dependencies and build

- Inspect `pom.xml` before proposing a dependency.
- Check whether the project already has a suitable dependency or built-in capability.
- Evaluate compatibility with Java 25, Spring Boot 4.2.0, and the project's dependency management.
- Consider maintenance, security, licensing where relevant, and transitive impact.
- Include any proposed dependency in the plan with a short justification.
- Wait for approval before adding or changing dependencies in `pom.xml`.
- You may modify `pom.xml` after approval.
- Do not change `application.properties`.

## File and configuration safety

Never:
- Delete project files.
- Modify an already-applied Flyway migration.
- Change `application.properties`.
- Disable or weaken tests.
- Ignore compilation errors or test failures.
- Add JaCoCo exclusions without approval.
- Make unrelated refactors outside the approved scope.

Preserve existing environment and application configuration. If a requested change requires a prohibited modification, explain the conflict and ask for direction.

## Completion report

After implementation, report briefly:

1. **Implemented:** what changed.
2. **Reason:** why this approach was selected.
3. **Files:** files created or modified.
4. **Tests:** tests and quality checks executed, with results and coverage.
5. **Attention:** remaining risks, blockers, or relevant follow-up items.

Keep each topic simple and concise, approximately 50 words or less. Do not claim that a test, build, or coverage check passed unless it was actually executed and passed.

## Reference files

Read the relevant reference before working on that topic:
- Architecture: `references/architecture.md`
- Java conventions: `references/java-standards.md`
- Database and migrations: `references/database-standards.md`
- API errors and validation: `references/exception-handling.md`
- Tests and coverage: `references/testing-standards.md`
- Workflow and approvals: `references/workflow.md`
