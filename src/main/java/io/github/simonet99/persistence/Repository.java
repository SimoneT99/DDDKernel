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

package io.github.simonet99.persistence;

import io.github.simonet99.error.DomainError;
import io.github.simonet99.error.DomainNone;
import io.github.simonet99.error.DomainResult;
import io.github.simonet99.model.AggregateId;
import io.github.simonet99.model.BaseAggregate;

import java.util.Optional;


/**
 * Standard persistence port for an aggregate: one aggregate, identified by its id, per operation.
 * It is the minimal starting point; an aggregate that needs more (queries, pagination, batches)
 * should define its own repository instead of growing this one.
 * <p>
 * Deliberately absent:
 * <ul>
 *   <li>{@code loadAll}: it does not scale. Listings belong to a read model / query port.</li>
 *   <li>{@code saveAll}: a transaction spanning several aggregates is an application-layer decision
 *       (call {@link #save} several times inside one transaction).</li>
 * </ul>
 * <b>Error handling.</b> Expected failures are returned as a {@link DomainResult} carrying a {@link DomainError};
 * unexpected ones (connection lost, timeout, I/O, bugs) are never wrapped in a result: implementations
 * throw an unchecked exception, with the original cause attached and without leaking
 * technology-specific types (JPA, JDBC...) through this port.
 * <p>
 * For example: a concurrent save that breaches the optimistic locking rule is a domain-level error and
 * should be returned as a domain error defined by the application. A timeout is an unexpected failure
 * and should be thrown, not wrapped.
 * <p>
 * Versioning is not provided by the kernel: concrete aggregates carry their own version and the
 * repository implementation enforces it.
 * <p>
 * It can be implemented per aggregate type, or generically for several.
 * 
 * @param <A> the aggregate type
 * @param <I> the aggregate id type
 */
public interface Repository<A extends BaseAggregate<I>, I extends AggregateId<?>, TDomainError extends DomainError> {

    /**
     * Retrieves an aggregate by id.
     * An absent aggregate is a normal outcome, not an error: the caller (typically a handler)
     * decides whether to translate it into a "not found" failure.
     *
     * @param id the aggregate id; must not be {@code null}
     * @return the aggregate, or empty if none exists with that id
     */
    Optional<A> findById(I id);

    /**
     * Persists the aggregate, creating it or updating the existing one, as a single unit.
     * An {@code Err} does not roll back the surrounding transaction: the caller must do it, and must not
     * ignore the result, otherwise the failed write is lost silently. A typical reaction is to reload the
     * aggregate, reapply the command and retry, or to report the conflict upstream.
     * <p>
     * Unexpected failures are thrown as unchecked exceptions, not returned.
     *
     * @param aggregate the aggregate to persist; must not be {@code null}
     * @return {@code Ok} when persisted, {@code Err} with a {@link DomainError} for an expected failure
     */
    DomainResult<DomainNone, TDomainError> save(A aggregate);
}