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

package org.immutables.criteria.matcher;

import org.immutables.criteria.expression.Collation;
import org.immutables.criteria.expression.Ordering;
import org.immutables.criteria.personmodel.PersonCriteria;
import org.junit.jupiter.api.Test;

import static org.immutables.check.Checkers.check;

/** The path a sort key is built from, which is the field a backend orders by. */
class OrderMatcherTest {

  private final PersonCriteria person = PersonCriteria.person;

  @Test
  void simplePath() {
    check(path(person.fullName.asc())).is("fullName");
    check(path(person.age.desc())).is("age");
  }

  @Test
  void nestedPath() {
    check(path(person.bestFriend.value().hobby.asc())).is("bestFriend.hobby");
    check(path(person.address.value().city.asc())).is("address.city");
  }

  /** A sort key is not scoped to an element, so it keeps the prefix {@code any()} stepped into. */
  @Test
  void pathThroughArray() {
    check(path(person.pets.any().name.asc())).is("pets.name");
    check(path(person.pets.any().type.desc())).is("pets.type");
    check(path(person.pets.any().toys.any().name.asc())).is("pets.toys.name");
    check(path(person.pets.any().address.value().city.asc())).is("pets.address.city");
  }

  @Test
  void directionIsKept() {
    check(direction(person.pets.any().name.asc())).is(Ordering.Direction.ASCENDING);
    check(direction(person.pets.any().name.desc())).is(Ordering.Direction.DESCENDING);
  }

  private static String path(Ordering ordering) {
    return ((Collation) ordering).path().toStringPath();
  }

  private static Ordering.Direction direction(Ordering ordering) {
    return ((Collation) ordering).direction();
  }
}
