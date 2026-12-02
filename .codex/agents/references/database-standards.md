# Database and Persistence Standards

## 1. Inspect before changing

Before modifying an entity, repository, query, or persistence adapter:
- Inspect the current entity and repository.
- Inspect existing SQL scripts and Flyway migrations.
- Inspect JPA and datasource configuration without changing prohibited configuration.
- Identify consumers and existing data constraints.
- Describe the database impact in the plan.

## 2. Hibernate schema behavior

- Keep `spring.jpa.hibernate.ddl-auto=validate`.
- Do not change `application.properties`.
- Do not rely on Hibernate to create or update the schema.
- Ensure entity mappings match the database schema.

## 3. Flyway

Use Flyway for schema evolution when it is configured in the project.

- Create a new migration for a new schema change.
- Never edit a migration that has already been applied.
- Do not assume a migration is unapplied. Check project conventions and available migration history when possible.
- If migration status cannot be established, ask before changing migration files.
- Keep migrations ordered and follow the existing naming convention.
- Do not delete migration files.

## 4. SQL and schema review

Evaluate the need and impact of:
- Primary keys and foreign keys.
- Unique constraints.
- Not-null and check constraints.
- Indexes and composite indexes.
- Data types and column lengths.
- Numeric precision and scale.
- Nullability and default values.
- Referential integrity.
- Query plans and performance for important queries.

Do not add indexes or constraints without considering write cost, query patterns, and business requirements.

## 5. JPA and repositories

- Keep persistence entities in the output adapter.
- Do not expose JPA entities through controllers or core contracts.
- Keep repository access behind the appropriate output port in hexagonal backend services.
- Avoid unnecessary eager relationships and unbounded collection loading.
- Avoid N+1 query patterns.
- Use pagination for potentially large result sets.
- Keep query behavior explicit and test important persistence behavior with PostgreSQL integration tests.

## 6. Database changes in the plan

For every persistence change, explain:
- Which table or collection changes.
- Whether existing data is affected.
- Whether a migration is required.
- Which constraints and indexes are relevant.
- Whether the change is backward-compatible.
- Which integration tests will verify it.
