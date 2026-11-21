# ADR 0001: Scope and philosophy of the DDD kernel

- Status: Accepted
- Date: 2026-11-21

## Context

The kernel provides everything needed to start implementing a domain with DDD without writing the
initial boilerplate. It must not implement infrastructure: persistence, messaging and transactions
are choices of whoever uses it. The first draft contradicted this by including `IEventQueue` and
`IEventBus`, which impose an outbox with polling and imperative handler registration.

## Decision

The kernel contains only what the domain and application layers use directly, and nothing that
decides how things are stored or transported.

1. **Included:** `BaseAggregate`, `BaseEntity`, typed ids (`AggregateId`, `EntityId`), `IDomainEvent`,
   `EventId`, `IEventHandler`, `DomainResult`, `DomainError`, `DomainNone`, `Repository`.
2. **Event delivery is out of scope.** `IEventBus` and `IEventQueue` are removed, and no replacement
   port (e.g. a publisher) is added. The aggregate collects events; how they reach handlers (outbox,
   broker, Spring, Pipelinr, in-process...) is entirely up to the user.
3. **Errors.** Expected failures are returned as `DomainResult` carrying a `DomainError`; unexpected
   ones are thrown as unchecked exceptions. There is a single error contract: no parallel
   hierarchies such as `SaveError`.
4. **Optimistic locking is a domain-level error.** `Repository.save` returns
   `DomainResult<DomainNone, DomainError>`. The version is not part of `BaseAggregate`: concrete
   aggregates own it and the repository implementation enforces it.
5. **`DomainNone` instead of `Void`** for outputs with nothing to return, so `Ok.value` is never null.
6. **`EventId` is a value object** (`record EventId(UUID value)`), usable as deduplication key.
7. **`clearEvents()` stays public.** It is meant to be called by concrete repositories; the kernel
   trusts the developer instead of restricting visibility.
8. **License.** Apache 2.0.

## Consequences

- No infrastructure choice is imposed; the kernel integrates with any stack.
- Each project writes the glue between aggregate, repository and event delivery.
- Delivery guarantees (at-least-once, ordering, atomicity with the save) are not enforced by the
  kernel; they are documented as recommendations in the README.
- Typing of events is lost at dispatch time (`IDomainEvent<?>`). This is accepted, as in other
  mediator-style libraries.

## Deferred

- Visibility and safety of event handling on `BaseAggregate` (e.g. pull-and-clear).
- A typed error parameter on `Repository`, if exhaustive handling of save errors is needed.