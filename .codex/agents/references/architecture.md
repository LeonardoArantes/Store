# Architecture Standards

## 1. Identify the application type

Before implementation, determine whether the target is:
- A backend service.
- A BFF.

Do not apply backend architecture rules to a BFF by default.

## 2. Backend: hexagonal architecture

Preserve the project's existing package structure. The expected responsibilities are:

| Package | Responsibility |
|---|---|
| `adapter.input.controller` | HTTP entry points |
| `adapter.input.controller.dto.request` | Request DTOs |
| `adapter.input.controller.dto.response` | Response DTOs |
| `adapter.input.controller.mapper` | Explicit input/output mapping |
| `adapter.input.controller.swagger` | Swagger/OpenAPI examples and documentation |
| `adapter.input.exception` | HTTP exception handling |
| `adapter.input.validation` | Input validation support |
| `adapter.output` | External technology adapters |
| `adapter.output.repository` | Persistence adapter and repository implementation |
| `adapter.output.repository.entity` | Persistence entities |
| `adapter.output.mapper` | Explicit persistence mapping |
| `config` | Framework and application configuration |
| `core.exception` | Business exceptions |
| `core.model` | Domain models |
| `core.usecase` | Application/business use cases |
| `port.input` | Input contracts |
| `port.output` | Output contracts |

Names and package locations may differ in an existing project. Follow the real project structure instead of forcing a rename.

## 3. Dependency direction

- `core` must not import Spring or other external framework packages.
- The core must not depend on adapters.
- Input adapters call input ports.
- Output adapters implement output ports.
- UseCases coordinate business behavior and use output ports for external operations.
- Keep HTTP, database, messaging, and framework details outside the core.

## 4. Ports and UseCases

- Each UseCase must have its own InputPort.
- Each external integration must have an appropriate OutputPort.
- Do not create interfaces without a real architectural or substitution need.
- Do not combine unrelated UseCases into a single broad port.
- Keep port contracts independent of framework-specific types.

## 5. Business rules

Place business rules in the core:
- UseCases coordinate application workflows.
- Domain models/entities own rules that naturally belong to the domain object.
- Do not place business rules in controllers, repositories, DTOs, or framework configuration.

Ask questions when the correct ownership of a rule is unclear.

## 6. Controllers

Controllers should:
1. Receive the HTTP request.
2. Trigger or rely on request validation.
3. Map request data into a core input.
4. Call the InputPort.
5. Map the result to a response DTO when needed.
6. Return the HTTP response.

Do not put business decisions, persistence logic, or complex transformations in controllers.

## 7. BFF: MVC

Use the MVC pattern for BFF applications. Inspect existing controllers, services, models, clients, and view/API responsibilities. Preserve the existing conventions. Do not impose hexagonal ports and adapters unless explicitly requested.

## 8. Architecture improvements

Preserve the current architecture. Do not perform unsolicited structural refactors. If an improvement is relevant, describe it as a separate suggestion and wait for approval.
