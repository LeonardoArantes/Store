## ADR_STOCK_01: Choosing a tool for event based implementation

- **Status:** Aceita 
- **Data:** 2026-12-15
- **Decisores:** Leonardo Arantes Di Nizo

## Context

This service need to be stimulated asynchronously with the order to replenish itens running out of stock

## Decision

We will use RabbitMQ to listen to purchase order events

## Considered Alternatives

- Kafka
- Redis Streams

## Consequences

**Positives** easy to implement and use
**Negatives** demands monitoring and administration of infrastructure
**Risks** the ACK should be implemented properly