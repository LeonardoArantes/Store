# Back Order Management

Manages the store's **purchase orders**: what was ordered from a supplier, what was actually delivered, and when the purchase was paid for.

When an order is finalized, the service tells `back-stock-management`, through RabbitMQ, to add the received items to the stock.

## Contents

- [How it works](#how-it-works)
- [Architecture](#architecture)
- [API](#api)
- [Try it: a complete order](#try-it-a-complete-order)
- [Errors](#errors)
- [Data model](#data-model)
- [Running the service](#running-the-service)
- [Tests](#tests)
- [Known limitations](#known-limitations)

## How it works

There is a single endpoint, `POST /order/events`. Instead of editing an order directly, you report **what happened** to it by sending an event, and the service moves the order to its next status.

```mermaid
stateDiagram-v2
    state "ORDER_ISSUED" as issued
    state "ORDER_APPROVED" as approved
    state "ORDER_APPROVED_LESS_ITEMS" as less
    state "ORDER_WAITING_PAYMENT" as waiting
    state "ORDER_FINALIZED" as finalized
    state "ORDER_CANCELED" as canceled

    [*] --> issued: ORDER_ISSUED
    issued --> approved: ORDER_RECEIVED (full quantity)
    issued --> less: ORDER_RECEIVED (any item short)
    approved --> waiting: ORDER_WAITING_PAYMENT
    less --> waiting: ORDER_WAITING_PAYMENT
    waiting --> finalized: ORDER_FINALIZED
    issued --> canceled: ORDER_CANCELED
    approved --> canceled: ORDER_CANCELED
    less --> canceled: ORDER_CANCELED
    waiting --> canceled: ORDER_CANCELED
    finalized --> [*]
    canceled --> [*]
```

The boxes are statuses and the arrows are the events you send.

| Event | Meaning | What the service does |
|---|---|---|
| `ORDER_ISSUED` | We placed an order with a supplier | Creates the order and calculates its total value |
| `ORDER_RECEIVED` | The goods arrived | Compares the received items with the ordered ones, then approves the order |
| `ORDER_WAITING_PAYMENT` | The order is ready to be paid | Changes the status |
| `ORDER_FINALIZED` | The purchase is complete | Changes the status and sends one stock message per item |
| `ORDER_CANCELED` | The purchase was called off | Changes the status; the order stays in the database |

Rules worth knowing:

- **Receiving less than ordered:** the quantity is reduced, the total is recalculated, and the status becomes `ORDER_APPROVED_LESS_ITEMS`.
- **Receiving more than ordered:** the ordered quantity is kept.
- **Receiving different SKUs:** the event is rejected. The received SKUs must be exactly the ordered ones.
- **Issuing twice with the same `Idempotency-Key`:** the existing order is returned and no duplicate is created.

## Architecture

The service uses **Hexagonal Architecture (Ports and Adapters)**. The business rules sit in the core and know nothing about HTTP, PostgreSQL, or RabbitMQ. They only talk to interfaces (*ports*), which the *adapters* implement.

![Component diagram of back-order-management](docs/order_management_component_diagram.svg)

The path of a request, from top to bottom:

1. `OrderEventController` receives the HTTP request and converts it to an `OrderEvent`.
2. `ProcessOrderEventUsecase` asks `Validation` to check the event.
3. `OrderEventHandlerFactoryUsecase` picks the handler for that event type.
4. The handler applies the business rule and saves the order through `OrderRepositoryAdapter`.
5. For `ORDER_FINALIZED` only, `RabbitStockMessagePublisher` sends the stock messages.

Steps 2 to 5 run in one database transaction, so a failure in any of them undoes the change to the order.

The editable source is [order_management_component_diagram.drawio](docs/order_management_component_diagram.drawio), which opens in [draw.io](https://www.drawio.com/). The README shows the SVG, so export it again after changing the diagram. The view of the whole store is in the [Product diagram file](../back-product-management/docs/product_management_component_diagram.drawio).

### Where to find things

Packages are under `src/main/java/br/com/back/order/management`.

| Package | Responsibility |
|---|---|
| `adapter/input` | REST controller, request and response DTOs, error handling |
| `adapter/output` | Persistence, RabbitMQ publishing, logging |
| `core/model` | Domain models, such as `PurchaseOrder` and `OrderStatus` |
| `core/usecase` | Event processing, with one handler per event type in `handler` |
| `core/validation` | Event validation rules |
| `core/exception` | Business exceptions and error codes |
| `port` | Interfaces between the core and the adapters |
| `config` | Spring beans and the transaction around each event |

**Main technologies:** Java 25, Spring Boot 4.2, Spring Data JPA, PostgreSQL, Flyway, RabbitMQ, Resilience4j, and springdoc OpenAPI.

## API

`POST /order/events`

| Field | Where | Required |
|---|---|---|
| `Idempotency-Key` | Header | Only for `ORDER_ISSUED`, up to 100 characters |
| `eventType` | Body | Always |
| `supplier` | Body | Always, up to 255 characters |
| `orderId` | Body | For every event except `ORDER_ISSUED`, where it is not allowed |
| `items` | Body | For `ORDER_ISSUED` and `ORDER_RECEIVED` |
| `items[].sku` | Body | In every item: letters, digits, and hyphens, up to 50 characters, not repeated |
| `items[].quantity` | Body | In every item, greater than zero |
| `items[].unitPrice` | Body | Only for `ORDER_ISSUED`: greater than zero, up to 2 decimal places |

A successful `ORDER_ISSUED` returns `201`; the other events return `200`. The body is always the current state of the order:

```json
{
  "orderId": 1,
  "status": "ORDER_ISSUED",
  "orderValue": 12800.00
}
```

With the service running, the interactive documentation is at `/swagger-ui.html`.

## Try it: a complete order

Before you start, `PROD-0001` must exist in `products`; use another SKU if you prefer. The examples assume port `8083`, the Docker default. Use `8080` when running from the IDE.

**1. Issue an order for 4 units**

```bash
curl -i http://localhost:8083/order/events \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: my-first-order" \
  -d '{
    "eventType": "ORDER_ISSUED",
    "supplier": "Supplier A",
    "items": [{ "sku": "PROD-0001", "quantity": 4, "unitPrice": 3200.00 }]
  }'
```

The status is `ORDER_ISSUED` and the value is `12800.00`. Copy the returned `orderId` and use it in place of `1` below.

**2. Receive only 2 of them**

```bash
curl -i http://localhost:8083/order/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "ORDER_RECEIVED",
    "supplier": "Supplier A",
    "orderId": 1,
    "items": [{ "sku": "PROD-0001", "quantity": 2 }]
  }'
```

The status is `ORDER_APPROVED_LESS_ITEMS` and the value drops to `6400.00`.

**3. Move it to payment**

```bash
curl -i http://localhost:8083/order/events \
  -H "Content-Type: application/json" \
  -d '{ "eventType": "ORDER_WAITING_PAYMENT", "supplier": "Supplier A", "orderId": 1 }'
```

**4. Finalize it**

```bash
curl -i http://localhost:8083/order/events \
  -H "Content-Type: application/json" \
  -d '{ "eventType": "ORDER_FINALIZED", "supplier": "Supplier A", "orderId": 1 }'
```

The status is `ORDER_FINALIZED`, and a message with 2 units of `PROD-0001` goes to the stock queue.

## Errors

| Status | When it happens |
|---|---|
| `400` | A field or the `Idempotency-Key` is missing or invalid, or the event type is unknown |
| `404` | The order does not exist, or a SKU is not in `products` |
| `409` | The current status does not allow the event, or a database constraint was violated |
| `422` | The received SKUs are not the ordered ones |
| `503` | The stock message could not be published after 3 attempts |

Every error handled by the service has the same format:

```json
{
  "errors": [
    { "field": "eventType", "message": "Order status ORDER_ISSUED does not allow this event." }
  ]
}
```

## Data model

| Table | Content |
|---|---|
| `order_table` | One row per order: supplier, status, total value, dates, and idempotency key |
| `order_items` | One row per SKU in the order: quantity and unit price |

The service shares the Product Management database because `order_items.sku` references `products.sku`. This has two consequences:

- **Product migrations must run first**, otherwise the `products` table does not exist.
- Flyway keeps this service's history in its own table, `flyway_schema_history_order`. It baselines the existing schema at version `0` and then applies `V1__create_order_tables.sql`.

Hibernate only validates the schema at startup; it never changes it.

## Running the service

You need Docker and, to run outside a container, Java 25 and Maven. Run all commands from the **repository root**.

### 1. Configure the environment

The settings come from the `.env` file in the repository root. If you don't have one, copy `.env.example` to `.env` and fill it in.

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL of the Product Management database |
| `DB_PORT`, `DB_PRODUCT_MANAGEMENT` | Port and database name, used by the Compose files |
| `DB_USERNAME`, `DB_PASSWORD` | Database credentials |
| `STOCK_UPDATE` | Name of the queue read by `back-stock-management` |
| `RABBITMQ_HOST`, `RABBITMQ_PORT` | RabbitMQ address |
| `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD` | RabbitMQ credentials |

### 2. Start the service

**With Docker.** The order matters: Product creates the `products` table, and Stock brings up RabbitMQ and the shared network.

```bash
docker compose --env-file .env -f docker-compose.yml up -d
docker compose --env-file .env -f back-product-management/compose.yaml up --build -d
docker compose --env-file .env -f back-stock-management/compose.yaml up --build -d
docker compose --env-file .env -f back-order-management/compose.yaml up --build -d
```

The service answers on `http://localhost:8083`. Set `ORDER_APP_PORT` to use another port.

**From the IDE.** Start PostgreSQL, RabbitMQ, and Stock, which creates the queue:

```bash
docker compose --env-file .env -f docker-compose.yml up -d
docker compose --env-file .env -f back-stock-management/compose.yaml up --build -d
```

Then run the `Application` class with the repository root as the working directory, so that `.env` is found. The service answers on `http://localhost:8080`. Product uses the same port in Docker, so stop its container first.

### Common problems

| Symptom | Likely cause |
|---|---|
| `Connection to localhost:5432 refused` at startup | PostgreSQL is not running. Run the first `docker compose` command above. |
| The `V1` migration fails because `products` does not exist | Product has never run against this database. Start it once. |
| `503` when finalizing an order | RabbitMQ is not running, or the queue does not exist because Stock has not started. |
| Port `8080` is already in use | The Product container is running. |

## Tests

```bash
mvn -f back-order-management/pom.xml test
```

The PostgreSQL integration test uses Testcontainers, so Docker must be running. `mvn verify` also requires 90% line coverage.

## Known limitations

- **The database and RabbitMQ do not share a transaction.** If an order has several items and publishing fails halfway, the order is rolled back, but messages already accepted by RabbitMQ cannot be recalled.
- **Inactive products are accepted.** Only the existence of the SKU is checked, not whether the product is active.
- **There is no query endpoint.** To see saved orders, query the database.

Open decisions and next steps are in [TODO.MD](TODO.MD).
