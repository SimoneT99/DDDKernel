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

/**
 * Marker for an expected business failure returned by a handler.
 * Each feature should model its errors as a sealed hierarchy implementing this interface.
 * Unexpected failures are not errors: they are thrown.
 */
public interface DomainError {
}
