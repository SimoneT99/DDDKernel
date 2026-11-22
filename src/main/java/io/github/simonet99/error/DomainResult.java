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

package io.github.simonet99.error;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Outcome of a handler: either {@link Ok} with an output or {@link Err} with an expected failure.
 * <p>
 * The output type {@code R} is unconstrained (DTOs, lists, {@code Optional}, {@code Void}...).
 * The error type {@code E} must be a {@link DomainError}, typically a sealed hierarchy owned by the feature.
 * <p>
 * Intended usage:
 * <ul>
 *   <li><b>Features</b> build results with {@link #ok(Object)} and {@link #err(DomainError)}
 *       and return early on failure. Callers inspect a result with {@link #fold} or, for manual
 *       control, with {@link #getValue()} and {@link #getError()}.</li>
 * </ul>
 * An {@link Err} does not roll back the host transaction by itself: the caller must do it.
 * Unexpected failures (infrastructure, bugs) are never wrapped in a result; they are thrown.
 * <p>
 * All type inspection ({@code instanceof}) is confined to this interface, so that no other code has to
 * perform it.
 *
 * @param <R> the output type carried by {@link Ok}
 * @param <E> the expected-failure type carried by {@link Err}
 */
public sealed interface DomainResult<R, E extends DomainError> permits DomainResult.Ok, DomainResult.Err {

    /**
     * Successful outcome.
     *
     * @param value the handler output; never {@code null}
     */
    record Ok<R, E extends DomainError>(R value) implements DomainResult<R, E> {
        public Ok {
            Objects.requireNonNull(value, "value");
        }
    }

    /**
     * Expected business failure.
     *
     * @param error the failure; never {@code null}
     */
    record Err<R, E extends DomainError>(E error) implements DomainResult<R, E> {
        public Err {
            Objects.requireNonNull(error, "error");
        }
    }

    /**
     * Creates a successful result. Use it in a handler when the operation completed.
     *
     * @param value the output; never {@code null}
     */
    static <R, E extends DomainError> DomainResult<R, E> ok(R value) {
        Objects.requireNonNull(value, "value");
        return new Ok<>(value);
    }

    /**
     * Creates a failed result. Use it in a handler for an <i>expected</i> business failure
     * (validation, not found, conflict...). For unexpected failures throw an exception instead.
     *
     * @param error the failure; must not be {@code null}
     * @throws NullPointerException if {@code error} is {@code null}
     */
    static <R, E extends DomainError> DomainResult<R, E> err(E error) {
        Objects.requireNonNull(error, "error");
        return new Err<>(error);
    }

    /**
     * Tells whether this result is an {@link Ok}.
     * this is meant for simple checks such as assertions in tests.
     */
    default boolean isOk() {
        return this instanceof Ok;
    }

    /**
     * Tells whether this result is an {@link Err}.
     * this is meant for simple checks such as assertions in tests.
     */
    default boolean isErr() {
        return this instanceof Err;
    }

    /**
     * Collapses this result into a single value: applies {@code onOk} to the output or {@code onErr}
     * to the error. This is the way for callers (controllers, tests) to inspect a result.
     */
    default <T> T fold(Function<? super R, ? extends T> onOk, Function<? super E, ? extends T> onErr) {
        Objects.requireNonNull(onOk, "onOk");
        Objects.requireNonNull(onErr, "onErr");
        if (this instanceof Ok<R, E> ok) {
            return onOk.apply(ok.value());
        }
        return onErr.apply(((Err<R, E>) this).error());
    }

    /**
     * Manual access to the output: present only if this is an {@link Ok}.
     * Named differently from the {@code value()} accessor of {@link Ok}, which is not on this interface.
     */
    default Optional<R> getValue() {
        return this instanceof Ok<R, E> ok ? Optional.of(ok.value()) : Optional.empty();
    }

    /**
     * Manual access to the error: present only if this is an {@link Err}.
     */
    default Optional<E> getError() {
        return this instanceof Err<R, E> err ? Optional.of(err.error()) : Optional.empty();
    }
}
