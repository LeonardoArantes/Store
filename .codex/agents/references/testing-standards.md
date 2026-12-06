# Testing and Coverage Standards

## 1. General rule

Test all meaningful executable logic in classes included by the project's JaCoCo configuration. This includes:
- Business rules.
- Validations.
- Conditional branches.
- Boundary conditions.
- Success paths.
- Failure and exception paths.
- Relevant state transitions.

Do not test only the happy path.

## 2. JaCoCo is the source of truth

Before writing tests:
1. Inspect the JaCoCo plugin and rules in `pom.xml`.
2. Read the configured `<excludes>`.
3. Respect the exclusions exactly.
4. Do not add, remove, or change exclusions without explicit user approval.
5. verify the coverage by jacoco installed on the project: path: \store\<nome-do-serviço>\target\site\jacoco\index.html

The currently supplied exclusion list is:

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

The actual `pom.xml` in the current project takes precedence if the configuration has changed. Never assume a class is excluded based only on its name or perceived simplicity.

## 3. Coverage target

- Target at least 90% coverage per class, as enforced by the project's current JaCoCo setup.
- Follow the configured JaCoCo rules and verification thresholds.
- Do not invent a new threshold or silently change the existing one.
- Do not manipulate exclusions to achieve the target.
- Report the actual coverage result.

## 4. Test types

Use the project's established test conventions.

| Component | Expected test approach |
|---|---|
| UseCases | Unit tests with JUnit 5 and Mockito |
| Business logic | Unit tests for rules, conditions, and edge cases |
| Controllers | HTTP/controller integration tests |
| Repositories | Integration tests with real PostgreSQL |
| Mappers | No dedicated mapper tests |
| Excluded classes | Follow the JaCoCo exclusions; test indirectly if needed to verify behavior |

Do not create mapper-specific tests. Mapping behavior may be exercised as part of controller or repository tests when relevant.

## 5. Mockito

- Use Mockito to isolate dependencies in unit tests.
- Mock external ports and collaborators, not the behavior being tested.
- Avoid excessive mocking of simple values or internal implementation details.
- Verify interactions when they are part of the behavior or contract.
- Prefer assertions on observable results and state.

## 6. PostgreSQL integration tests

When persistence behavior is changed, use PostgreSQL integration tests. Do not substitute an in-memory database for PostgreSQL-specific behavior unless the user approves that trade-off.

Follow the project's existing test infrastructure. If a real PostgreSQL test environment is not available, report the limitation instead of claiming integration coverage.

## 7. Execution before completion

Before completing implementation:
- Run relevant tests.
- Run the existing test suite.
- Run JaCoCo report/verification configured by the project.
- Run Maven compilation or package checks as appropriate.
- Report commands and actual outcomes.

Fix failures caused by new or modified code. Never disable tests, weaken assertions, or remove test cases to make the build pass.

If failures are unrelated to the change, explain them and ask before making broader changes.
