# ddd-kernel

Micro-library with the base classes and ports needed to start a DDD domain layer, without
infrastructure. Snapshot: the API may change. See [ADR 0001](docs/adr/0001-kernel-scope-and-philosophy.md).

## What is inside

- `model`: `BaseAggregate`, `BaseEntity`, `AggregateId`, `EntityId`
- `event`: `IDomainEvent`, `EventId`, `IEventHandler`
- `error`: `DomainResult`, `DomainError`, `DomainNone`
- `persistence`: `Repository`

## Event delivery (not provided)

Aggregates collect events with `addEvent`. Delivering them is up to you. Recommended guarantees:

- **Atomicity.** Persist events in the same transaction as the aggregate that raised them (e.g. an outbox).
- **At-least-once.** Handlers must be idempotent; `EventId` is the deduplication key.
- **Ordering.** Rely on a sequence decided by the store, not on `occurredAt`.
- **Failures.** Handlers throw; the deliverer owns retries and dead-lettering.

## Errors

Expected failures are returned as `DomainResult` with a `DomainError`; unexpected ones are thrown.
An optimistic locking conflict is a domain error returned by your `Repository` implementation;
the version lives in your concrete aggregate.

## License

Apache 2.0

## AI Notice

AI assistance was used to help write documentation and support development/operations tasks.