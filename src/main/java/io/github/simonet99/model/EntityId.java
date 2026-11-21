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

/**
 * Base contract for the identity of an entity.
 * <p>
 * An entity id is a value object wrapping the underlying identifier value.
 * Implementations are typically declared as Java records, which provide the
 * {@link #value()} accessor, immutability and value-based equality for free:
 * <pre>{@code
 * public record OrderLineId(UUID value) implements EntityId<UUID> {}
 * }</pre>
 *
 * @param <IdType> the type of the underlying identifier value (e.g. {@code UUID}, {@code Long}, {@code String})
 */
public interface EntityId<IdType> {

    /**
     * Returns the underlying identifier value.
     *
     * @return the raw identifier value
     */
    IdType value();
}