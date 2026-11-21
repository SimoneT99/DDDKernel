package io.github.simonet99;

import io.github.simonet99.error.DomainError;
import io.github.simonet99.error.DomainNone;
import io.github.simonet99.error.DomainResult;
import io.github.simonet99.event.EventId;
import io.github.simonet99.event.IDomainEvent;
import io.github.simonet99.model.AggregateId;
import io.github.simonet99.model.BaseAggregate;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KernelTest {

    record OrderId(UUID value) implements AggregateId<UUID> {}

    record OrderPlaced(EventId eventId, OrderId aggregateId, Instant occurredAt) implements IDomainEvent<OrderId> {}

    record NotFound() implements DomainError {}

    static class Order extends BaseAggregate<OrderId> {
        Order(OrderId id) {
            super(id);
        }

        void place() {
            addEvent(new OrderPlaced(EventId.newId(), getId(), Instant.now()));
        }
    }

    @Test
    void aggregatesWithSameClassAndIdAreEqual() {
        OrderId id = new OrderId(UUID.randomUUID());
        assertEquals(new Order(id), new Order(id));
        assertNotEquals(new Order(id), new Order(new OrderId(UUID.randomUUID())));
    }

    @Test
    void aggregateCollectsAndClearsEvents() {
        Order order = new Order(new OrderId(UUID.randomUUID()));
        order.place();
        assertEquals(1, order.getDomainEvents().size());
        assertThrows(UnsupportedOperationException.class, () -> order.getDomainEvents().clear());
        order.clearEvents();
        assertTrue(order.getDomainEvents().isEmpty());
    }

    @Test
    void eventIdIsAValueObject() {
        UUID uuid = UUID.randomUUID();
        assertEquals(new EventId(uuid), new EventId(uuid));
        assertNotEquals(EventId.newId(), EventId.newId());
    }

    @Test
    void domainResultOkAndErr() {
        DomainResult<DomainNone, DomainError> ok = DomainResult.ok(DomainNone.INSTANCE);
        DomainResult<DomainNone, DomainError> err = DomainResult.err(new NotFound());
        assertTrue(ok.isOk());
        assertTrue(err.isErr());
        assertThrows(NullPointerException.class, () -> DomainResult.err(null));
    }
}
