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

package io.github.simonet99.event;

/**
 * Reacts to a domain event of a given type.
 * <p>
 * Implementations must guarantee:
 * <ul>
 *   <li><b>Idempotence.</b> Delivery is at-least-once: the same event can reach the handler more than
 *       once (retries, crashes between handling and acknowledging). Handling it again must have no additional
 *       effect. {@link IDomainEvent#eventId()} is the natural deduplication key.</li>
 *   <li><b>Failure is loud.</b> If the event cannot be handled, the handler throws an unchecked exception
 *       and never swallows the failure. Retry policy and dead-letter handling belong to whoever delivers
 *       the event, not to the handler.</li>
 *   <li><b>No dependence on ordering across aggregates</b> and no assumption of being invoked in the
 *       same transaction or thread as the command that raised the event.</li>
 * </ul>
 *
 * @param <E> the event type handled
 */
public interface IDomainEventHandler<E extends IDomainEvent<?>> {

    /**
     * Handles the event. Must be idempotent.
     *
     * @throws RuntimeException if the event could not be handled, so that it is retried
     */
    void handle(E event);
}