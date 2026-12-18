# Stock Management Service

Stock Management consumes stock updates from RabbitMQ, validates each message, and persists quantities by product SKU and batch. The service uses hexagonal architecture and PostgreSQL with Flyway migrations.

## RabbitMQ message

The queue name is supplied through `STOCK_UPDATE` (default: `stock-update`). Messages use this JSON shape:

```json
{
  "messageId": "M1",
  "SKU": "ABC123",
  "batch": "L001",
  "amount_stock": 10,
  "unit_value": 12.80
}
```

`messageId` must be unique per producer message. Re-delivery of an already processed ID is acknowledged without changing stock. A new message for an existing SKU and batch adds its quantity and updates the stock date. A different batch creates a separate row. `SKU` and `batch` accept only letters and digits; quantities and unit values must be non-negative.

Invalid messages and unknown product SKUs are rejected to the configured dead-letter queue (`<STOCK_UPDATE>.dlq`). Database failures are left unsettled by the consumer; producer-side retry is outside this service.

## Configuration

Copy the repository `.env.example` to `.env` and configure the PostgreSQL connection. `RABBITMQ_USERNAME` and `RABBITMQ_PASSWORD` configure the local broker in Compose. Start the repository PostgreSQL service and Product Management first so its `products` table exists before the stock migration runs:

```powershell
docker compose up -d postgres
docker compose -f back-product-management/compose.yaml up --build
```

Then start RabbitMQ and Stock Management with:

```powershell
docker compose -f back-stock-management/compose.yaml up --build
```

The stock service is exposed on port `8081` by default (`STOCK_APP_PORT`); RabbitMQ management is available on port `15672` and AMQP uses port `5672`.

## Architecture

`StockListener` validates messages and calls `UpdateStockInputPort`. `UpdateStockUsecase` coordinates the operation through `StockRepository`, implemented by `StockAdapter`. Message registration and stock upsert occur in one PostgreSQL transaction. The `stock.sku` foreign key references the unique `products.sku` column.

## Tests

Unit tests cover validation, acknowledgments, use case behavior, and failure handling. PostgreSQL integration tests use Testcontainers and require Docker. JaCoCo is configured for at least 90% line coverage.
