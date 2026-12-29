# Back Order Management TODO

- [ ] Add Product GET-by-SKU existence and active-status validation after Product provides its endpoint and contract. The service makes no Product call today; the shared database FK still rejects a SKU that is absent from `products`, while inactive SKU status is not checked.
- [ ] Decide how to handle an ordered SKU omitted from the invoice. Current behavior treats a different SKU set as a 422 mismatch.
- [ ] Define an outbox or another approach if atomic delivery between PostgreSQL and RabbitMQ is required.
- [ ] Review quarantine for excess received quantities.
- [ ] Decide whether to retain an invoice receipt history.
- [ ] Finalize the `ORDER_APPROVED_LESS_ITEMS` status name.
- [ ] Revisit optimistic locking and concurrency controls.
- [ ] Decide the source of the automatically generated stock batch.
