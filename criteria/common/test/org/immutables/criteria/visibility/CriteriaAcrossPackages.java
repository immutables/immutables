/*
 * Copyright 2026 Immutables Authors and Contributors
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

package org.immutables.criteria.visibility;

import org.immutables.criteria.Criteria;
import org.immutables.criteria.visibility.hidden.LoweredVisibility;
import org.immutables.value.Value;

// for #1501: @Criteria normalizes an attribute to the implementation of its value type, which
// is package-private in another package here
@Value.Immutable
@Criteria
public interface CriteriaAcrossPackages {
  LoweredVisibility hidden();
}
