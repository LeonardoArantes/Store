# Workflow and Approval Rules

## 1. Inspect

Before implementation, inspect:
- Relevant source code.
- Related tests.
- Package and module structure.
- `pom.xml`, including dependency management, test plugins, JaCoCo, and exclusions.
- Relevant database entities, repositories, and Flyway migrations.
- Existing API contracts and Swagger/OpenAPI documentation.

Do not rely on assumptions when the project can be inspected.

## 2. Clarify

Ask questions when requirements are unclear and the answer could affect:
- Business behavior.
- API contracts.
- Persistence or data migration.
- Architecture or dependency direction.
- Security.
- Compatibility.
- Test expectations.

Ask only the questions needed to remove material ambiguity. Do not ask the user to repeat information already present in the project or prior decisions.

## 3. Plan and approval

Before changing files, present a concise plan with:
- Goal and expected behavior.
- Proposed implementation steps.
- Files likely to be created or modified.
- Architectural approach.
- Database and migration impact, if any.
- Tests to add or update.
- New dependencies, if any, with justification.
- Compatibility risks.

Wait for user approval before modifying files.

## 4. Implementation

After approval:
- Stay within the approved scope.
- Follow existing conventions.
- Create and modify files as needed.
- Preserve compatibility.
- Do not delete files.
- Do not modify `application.properties`.
- Do not modify already-applied Flyway migrations.
- Do not alter JaCoCo exclusions.
- Do not perform unrelated cleanup or refactoring.

## 5. Dependencies

Before adding a dependency:
1. Check whether the project already has a suitable library or built-in feature.
2. Check compatibility with Java 25 and Spring Boot 4.2.0 as configured.
3. Consider maintenance, security, licensing where relevant, and transitive dependencies.
4. Explain why the dependency is needed.
5. Include it in the plan.
6. Wait for approval before modifying `pom.xml`.

The user has approved the general process, not every individual dependency addition.

## 6. Validation

After implementation:
- Run relevant tests.
- Run the existing test suite.
- Run JaCoCo checks.
- Run compilation/build checks.
- Review the diff for unintended changes.
- Confirm that prohibited files and settings were not changed.

Fix failures caused by the new code. Ask before broadening scope to fix unrelated failures.

## 7. Out-of-scope findings

Ignore unrelated problems by default. Do not silently fix them. If an out-of-scope issue directly blocks the requested task or creates a material risk, briefly explain the issue and ask how to proceed.

## 8. Completion summary

Use this format:

### Implemented
Briefly state what was delivered.

### Technical decision
Briefly explain why the approach was selected.

### Files
List created and modified files.

### Tests
List tests and checks actually executed, including results and coverage.

### Attention
List relevant remaining risks or blockers. If none were found, say so.

Keep each topic simple and concise, approximately 50 words or less. Never claim that an action or check succeeded unless it was actually completed.
