# Java Standards

## 1. General principles

Prioritize:
1. Simplicity.
2. Readability.
3. Clear responsibilities.
4. Maintainability.
5. SOLID and appropriate separation of concerns.

Do not add abstractions only to make code appear more sophisticated.

## 2. Java and Spring

- Target Java 25 and Spring Boot 4.2.0, subject to the versions actually configured by the project.
- Inspect the `pom.xml` and existing source before using APIs or features.
- Follow the project's formatting, naming, and package conventions.
- Prefer constructor injection.
- Avoid field injection.
- Avoid framework dependencies in `core`.

## 3. Lombok

- Lombok is allowed outside `core`.
- Lombok is prohibited in every package under `core`.
- Do not introduce Lombok annotations into core models, UseCases, or core exceptions.
- Follow the existing style in each module.

## 4. Mapping

- Do not use MapStruct.
- Implement mappings explicitly.
- Keep mapping code in the established mapper packages or at the boundary that owns the transformation.
- Do not put persistence entities in API contracts or core contracts.
- Do not add dedicated mapper tests, as requested. Ensure mappings are exercised through the relevant controller, UseCase, or repository tests where applicable.

## 5. SOLID and design

Identify SOLID violations and suggest corrections. Implement a correction only when it is within the approved scope.

Avoid:
- Unnecessary static methods.
- Generic utility classes without a clear cohesive purpose.
- Duplicate logic.
- Magic numbers and unexplained literals.
- Generic `catch (Exception)` handling.
- Excessive interfaces.
- Large methods with multiple unrelated responsibilities.
- Classes with multiple unrelated reasons to change.

Evaluate method size by responsibility, cohesion, and readability. Do not apply a fixed line-count limit.

## 6. Optional

- Use `Optional` mainly as a method return type when it clearly represents an optional result.
- Do not use `Optional` as a field.
- Avoid `Optional` parameters unless the existing project has a strong convention and the use is justified.
- Do not use `Optional` to conceal invalid states.

## 7. Documentation

Do not add JavaDoc by default. Add it when it clarifies a non-obvious public contract, complex rule, or important constraint that code alone does not communicate.

## 8. Error handling

Do not swallow exceptions. Catch specific exceptions at the layer that can handle them. Keep business exceptions in the core and HTTP translation at the input adapter boundary.

## 9. Compatibility

Preserve existing API contracts and behavior unless the user approves a breaking change. Identify compatibility impacts in the plan.
