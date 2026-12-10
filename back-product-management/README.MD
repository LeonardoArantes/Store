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

### Update product

`PUT /product/update` accepts the same validated product fields as product creation. The SKU identifies the existing product and remains unchanged. A successful update returns `200` with `{"message":"product updated"}`. An unknown SKU returns `404`; updates never create a product and preserve its active status.

### List Products

**Endpoint**

`GET /product/list?page=1&size=10`

Both query parameters are optional. `page` starts at `1` and defaults to `1`; `size` defaults to `10`.
The response includes the selected page and size, the total number of products, and the total number of pages.
When there are no products, the service returns `404` with the standard `errors` response.

### Update product active status

`PATCH /product/{sku}` accepts `{"isActive": true}` to reactivate a product or `{"isActive": false}` to discontinue it. The endpoint returns `200` with the product name and resulting state. Repeating the current state returns `409`; an unknown SKU returns `404`.

The `products.is_active` column defaults to `true`. Flyway applies database migrations automatically when the application starts. Existing Docker databases without Flyway history are baselined at version 3, so migration V4 adds this column while keeping existing products active. Empty databases are initialized by the versioned migrations; Docker's PostgreSQL initialization script creates the table first for newly initialized volumes. Existing list endpoints continue returning products without filtering by active status.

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

The database schema is managed with Flyway SQL migrations in
`src/main/resources/db/migration`. Flyway runs pending migrations at application
startup, before Hibernate validates the schema.

### JPA Configuration

The application uses the following Hibernate configuration:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

The `validate` option checks whether the database schema matches the entity mappings. It does not create or update tables.

## Run with Docker

The API runs in Docker and connects to PostgreSQL installed on the host
computer. This Compose file does not start a PostgreSQL container.

From the repository root, create the local environment file:

```powershell
Copy-Item .env.example .env
# Set DB_PASSWORD in .env to the password of the local PostgreSQL user.
```

On Ubuntu or WSL, use `cp` to create the environment file instead:

```bash
cp .env.example .env
# Set DB_PASSWORD in .env to the password of the local PostgreSQL user.
```

Then build and start the API:

```powershell
docker compose -f back-product-management/compose.yaml up --build -d
```

The API listens on `http://localhost:8080` by default. In the container,
Compose builds the database URL from `DB_HOST_DOCKER`, `DB_PORT`, and
`DB_PRODUCT_MANAGEMENT`; the default is
`jdbc:postgresql://host.docker.internal:5432/product_management_db`.
`DB_HOST=localhost` and `DB_URL` in `.env` are for applications running
directly on the host. The local PostgreSQL server must be running, listen on
the configured port, allow connections from Docker, and contain the configured
database and user. Set `DB_PASSWORD` in `.env`; do not commit that file.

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

To stop the API:

```powershell
docker compose -f back-product-management/compose.yaml down
```

To follow the API logs:

```powershell
docker compose -f back-product-management/compose.yaml logs -f
```

## Environment Configuration

Database configuration is managed through environment variables in the repository root `.env` file. For Docker, `DB_HOST_DOCKER` defaults to `host.docker.internal`; for applications running directly on the computer, use `DB_HOST=localhost` and the corresponding `DB_URL`.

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
