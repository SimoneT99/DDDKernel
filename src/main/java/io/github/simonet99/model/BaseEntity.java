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

import java.util.Objects;

/**
 * Base class for entities that live inside an aggregate.
 * <p>
 * It encapsulates the entity identity and provides identity-based equality
 * (two entities are equal if they are of the same class and have the same id).
 * Unlike {@link BaseAggregate}, it does not manage domain events: these are
 * raised and collected by the owning aggregate root.
 *
 * @param <TId> the type of the entity identifier
 */
public abstract class BaseEntity<TId extends EntityId<?>> {

    private final TId entityId;

    /**
     * Creates an entity with the given identity.
     *
     * @param id the entity id, must not be {@code null}
     * @throws NullPointerException if {@code id} is {@code null}
     */
    protected BaseEntity(TId id) {
        this.entityId = Objects.requireNonNull(id, "Entity ID cannot be null");
    }

    /**
     * Returns the identity of this entity.
     *
     * @return the entity id, never {@code null}
     */
    public TId getId() {
        // NOTE: Since EntityId should be an immutable Value Object,
        // returning the reference directly is completely safe.
        return this.entityId;
    }

    /**
     * Entities are equal when they have the same concrete class and the same id.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity<?> that = (BaseEntity<?>) o;
        return Objects.equals(entityId, that.entityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entityId);
    }
}