/*
 * Copyright 2026 Simone Tomada
 * Developed privately for educational purposes.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package io.github.simonet99.model;

import io.github.simonet99.event.IDomainEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class for aggregate roots.
 * <p>
 * It encapsulates the aggregate identity, provides identity-based equality
 * (two aggregates are equal if they are of the same class and have the same id),
 * and manages the domain events raised by the aggregate until they are
 * dispatched and cleared.
 *
 * @param <TAggregateId> the type of the aggregate identifier
 */
public abstract class BaseAggregate<TAggregateId extends AggregateId<?>> {

    private final TAggregateId aggregateId;
    private final List<IDomainEvent<TAggregateId>> domainEvents = new ArrayList<>();

    /**
     * Creates an aggregate with the given identity.
     *
     * @param id the aggregate id, must not be {@code null}
     * @throws NullPointerException if {@code id} is {@code null}
     */
    protected BaseAggregate(TAggregateId id) {
        this.aggregateId = Objects.requireNonNull(id, "Aggregate ID cannot be null");
    }

    /**
     * Returns the identity of this aggregate.
     *
     * @return the aggregate id, never {@code null}
     */
    public TAggregateId getId() {
        // NOTE: Since AggregateId should be an immutable Value Object,
        // returning the reference directly is completely safe.
        return this.aggregateId;
    }

    /**
     * Registers a domain event raised by this aggregate.
     *
     * @param domainEvent the event to register, must not be {@code null}
     * @throws NullPointerException if the event is {@code null}
     */
    protected void addEvent(IDomainEvent<TAggregateId> domainEvent) {
        Objects.requireNonNull(domainEvent, "Domain event cannot be null");
        this.domainEvents.add(domainEvent);
    }

    /**
     * Returns the domain events registered and not yet cleared.
     *
     * @return an unmodifiable view of the pending events
     */
    public List<IDomainEvent<TAggregateId>> getDomainEvents() {
        return Collections.unmodifiableList(this.domainEvents);
    }

    /**
     * Removes all pending domain events, typically after they have been dispatched.
     */
    public void clearEvents() {
        this.domainEvents.clear();
    }

    /**
     * Aggregates are equal when they have the same concrete class and the same id.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseAggregate<?> that = (BaseAggregate<?>) o;
        return Objects.equals(aggregateId, that.aggregateId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aggregateId);
    }
}