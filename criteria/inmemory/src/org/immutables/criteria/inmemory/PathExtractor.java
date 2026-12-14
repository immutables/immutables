/*
 * Copyright 2019 Immutables Authors and Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.immutables.criteria.inmemory;

import org.immutables.criteria.expression.Path;

import javax.annotation.Nullable;
import java.util.List;

interface PathExtractor {

  /**
   * Extract a value from {@code instance} given a {@code path}.
   */
  @Nullable
  Object extract(Path path, Object instance);

  /**
   * Extract every value {@code path} names in {@code instance}. A path which crosses an array
   * names one value per element; a path which is absent names none.
   */
  List<Object> extractAll(Path path, Object instance);
}
