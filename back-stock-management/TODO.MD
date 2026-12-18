# Stock Management TODO

## Stock update consumer

- [x] Add RabbitMQ AMQP 1.0 configuration and queue listener.
- [x] Validate stock update messages and route invalid messages to the dead-letter queue.
- [x] Persist stock by SKU and batch with additive quantities.
- [x] Deduplicate deliveries by `messageId`.
- [x] Add PostgreSQL Flyway migration and product SKU foreign key.
- [x] Add unit and PostgreSQL integration tests.
- [x] Document message contract and local service setup.
- [ ] Implement retry policy in the purchase-order producer.
