# Product Management Service

## Overview

Product Management is a microservice responsible for managing product information and persistence.

This project uses **Hexagonal Architecture (Ports and Adapters)** to separate business logic from external dependencies.

The initial MVP provides the product creation functionality. Additional operations will be implemented in future versions.

## Technologies

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- SLF4J

## Architecture

The application follows Hexagonal Architecture.

```text
product-management/
└── src/
    ├── main/
    │   ├── java/
    │   │   └── br/com/back/product/management/
    │   │       ├── adapter/
    │   │       │   ├── input/
    │   │       │   │   └── controller/
    │   │       │   │       ├── dto/
    │   │       │   │       └── mapper/
    │   │       │   └── output/
    │   │       │       ├── logger/
    │   │       │       ├── mapper/
    │   │       │       └── repository/
    │   │       ├── config/
    │   │       ├── core/
    │   │       │   ├── exception/
    │   │       │   ├── model/
    │   │       │   └── usecase/
    │   │       └── port/
    │   │           ├── input/
    │   │           └── output/
    │   └── resources/
    │       └── application.properties
    └── test/
```

### Layer responsibilities

| Layer | Responsibility |
|---|---|
| `adapter.input` | Handles incoming HTTP requests. |
| `adapter.output` | Implements external integrations, such as persistence and logging. |
| `core.model` | Contains domain models. |
| `core.usecase` | Contains application business operations. |
| `port.input` | Defines application input contracts. |
| `port.output` | Defines external dependency contracts. |
| `config` | Configures application beans. |

## Current Features

- Product creation.
- REST API endpoint.
- PostgreSQL integration.
- Product persistence using Spring Data JPA.
- DTO and domain mapping.
- Persistence entity mapping.
- Database-generated product ID.
- SKU uniqueness constraint.
- Execution and error logging.
- Environment configuration using `.env`.

## Product Model

The current product model contains:

| Attribute   | Type       |
|-------------|------------|
| id          | Long       |
| sku         | String     |
| name        | String     |
| description | String     |
| category    | String     |
| brand       | String     |
| barCode     | String     |
| costPrice   | BigDecimal |
| sellPrice   | BigDecimal |
| weight      | BigDecimal |

Category and brand are stored as simple string attributes. No entity relationships are implemented at this stage.

## API

### List Products

**Endpoint**

`GET /products/list?page=1&size=10`

Both query parameters are optional. `page` starts at `1` and defaults to `1`; `size` defaults to `10`.
The response includes the selected page and size, the total number of products, and the total number of pages.
When there are no products, the service returns `404` with the standard `errors` response.

**Success Response**

```json
{
  "data": [
    {
      "sku": "ddd4",
      "name": "part 1",
      "description": null,
      "category": "parts",
      "brand": "123456",
      "barCode": "123456",
      "costPrice": 10.00,
      "sellPrice": 90.90,
      "weight": 1.850
    }
  ],
  "page": 1,
  "size": 10,
  "totalElements": 25,
  "totalPages": 3
}
```

**Not Found Response**

```json
{
  "errors": [
    {
      "field": "n/a",
      "message": "Products not found."
    }
  ]
}
```

### Create Product

**Endpoint**

`POST /product/create`

**Request Body**

```json
{
  "sku": "SKU-001",
  "name": "Produto exemplo",
  "description": "Descrição do produto",
  "category": "Eletrônicos",
  "brand": "Samsung",
  "barCode": "7891234567890",
  "costPrice": 100.50,
  "sellPrice": 149.90,
  "weight": 1.000
}
```

**Success Response**

```json
{
  "code": "0001",
  "message": "Product Created"
}
```

## Database

The application uses PostgreSQL as its relational database.

Persistence is implemented through:

- Spring Data JPA.
- Hibernate ORM.
- `JpaRepository`.
- Database-generated identifiers using `GenerationType.IDENTITY`.

The current database schema is created manually using SQL.

### JPA Configuration

The application uses the following Hibernate configuration:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

The `validate` option checks whether the database schema matches the entity mappings. It does not create or update tables.

## Run with Docker

Docker Compose files are split by responsibility: the PostgreSQL service is
defined in the repository root (`docker-compose.yml`) so other projects can
reuse the same database server, while this service's API is defined in
`back-product-management/compose.yaml`.

From the repository root, create the local environment file and start PostgreSQL:

```powershell
Copy-Item .env.example .env
docker compose up -d
```

On Ubuntu or WSL, use `cp` to create the environment file instead:

```bash
cp .env.example .env
docker compose up -d
```

Then build and start the API:

```powershell
docker compose -f back-product-management/compose.yaml up --build -d
```

The API listens on `http://localhost:8080` by default. PostgreSQL is exposed on
`localhost:5432` for host tools; containers on the shared
`store-shared-services` network connect to it at `store-postgres:5432`.
The default database is `product_management`, with credentials configured by
`DB_USERNAME` and `DB_PASSWORD` in `.env`. `APP_PORT` and `DB_PORT` can be
changed to select different host ports.

## Tests

The PostgreSQL integration test uses Testcontainers and requires Docker Engine
to be running. Run it directly with Maven from `back-product-management`:

```bash
mvn test
```

To run the same Maven build in a container, from the repository root use:

```bash
docker compose -f back-product-management/compose.yaml --profile test run --rm test
```

The test runner mounts the Docker socket so Testcontainers can start PostgreSQL.

The root Compose file stores database data in the `postgres_data` volume. Its
initialization script creates the `products` table when the volume is first
created. The script does not run again for an already initialized volume.

To stop the API and database while preserving database contents:

```powershell
docker compose -f back-product-management/compose.yaml down
docker compose down
```

To follow the API logs:

```powershell
docker compose -f back-product-management/compose.yaml logs -f
```

## Environment Configuration

Database configuration is managed through environment variables in the repository root `.env` file.

Use `.env.example` as the starting point for local configuration.

Do not commit credentials or sensitive configuration values.

## Logging

The application uses a dedicated logging adapter.

Current logging responsibilities:

- Execution tracing.
- Error logging.

The logging implementation is decoupled through `LoggerOutputPort`.

## Current Limitations

The following features are not implemented yet:

- Centralized exception handling.
- Request and business validation.
- Automated tests.
- Product update.
- Product deactivation.
- Swagger/OpenAPI documentation.
- Database migrations.
- Authentication and authorization.

## Development Roadmap

See [TODO.md](TODO.md) for the planned implementation tasks.
