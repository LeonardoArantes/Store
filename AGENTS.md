# Repository Guidelines

## Project Structure & Module Organization

The product management service lives in `back-product-management/`. Production Java code is under `src/main/java/br/com/back/product/management/`, organized by hexagonal architecture: `core` holds domain logic, `port` defines contracts, and `adapter/input` and `adapter/output` handle HTTP and integrations. Application configuration and messages are in `src/main/resources/`; tests and test configuration are under `src/test/`. Database schema snapshots are in the root `scripts/` directory as `products_v1.sql`, `products_v2.sql`, and `products_v3.sql`. The `docs/` directory contains architecture diagrams.

## Build, Test, and Development Commands

Run Maven commands from `back-product-management/`:

- `mvn spring-boot:run` starts the service locally.
- `mvn test` runs the JUnit tests.
- `mvn verify` runs tests, creates the JaCoCo report, and checks the configured 90% line coverage threshold.
- `mvn package` builds the application JAR.

The service requires Java 25, PostgreSQL, and database settings configured via the environment variables listed in the root `.env.example`. Never commit real credentials or `.env` files.

## Coding Style & Naming Conventions

Follow the existing Java package layout and keep business rules in `core`, with infrastructure concerns behind ports and adapters. Use four spaces for Java indentation, `UpperCamelCase` for classes, `lowerCamelCase` for methods and fields, and descriptive names ending in their role where established (for example, `ProductAdapter` and `ProductManagementUsecase`). Name tests after the class under test with a `Test` suffix. Keep SQL snapshots versioned with the existing `products_vN.sql` pattern. No formatter or linter is configured in the Maven build; match surrounding code style.

## Testing Guidelines

Add or update JUnit tests in the corresponding package under `src/test/java`. Existing coverage exercises the controller, use case, and repository adapter. Run `mvn test` for focused changes and `mvn verify` before submitting changes that affect application behavior; the build enforces at least 90% line coverage for included classes.

## Commit & Pull Request Guidelines

Recent commits use short, imperative descriptions, sometimes with a `fix:` prefix (for example, `fix: ...`). Use a concise subject describing the change. A pull request should explain the behavior changed, note relevant configuration or SQL updates, link any related issue, and include request/response examples or screenshots when changing API or documentation behavior. Mention test commands and results.

## Security & Configuration Tips

Keep secrets out of source control. Use `.env.example` to document required variable names without values, and avoid logging database credentials or other sensitive data.
