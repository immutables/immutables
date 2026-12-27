/*
 * Copyright 2020 Immutables Authors and Contributors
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

package org.immutables.criteria.typemodel;

import org.immutables.check.IterableChecker;
import org.immutables.criteria.backend.Backend;
import org.immutables.criteria.matcher.IterableMatcher;
import org.immutables.criteria.personmodel.CriteriaChecker;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

/**
 * Testing {@link IterableMatcher#any()} functionality of the matcher.
 * At least one element in sub-array matches.
 */
public abstract class AnyTemplate {

  private final StringHolderRepository repository;
  private final StringHolderCriteria string = StringHolderCriteria.stringHolder;
  private final Supplier<ImmutableStringHolder> generator;

  protected AnyTemplate(Backend backend) {
    this.repository = new StringHolderRepository(backend);
    this.generator = TypeHolder.StringHolder.generator();
  }

  @Test
  void empty() {
    ids(string.array.any().is("")).isEmpty();
    ids(string.array.any().isNot("")).isEmpty();
    ids(string.array.any().is("a")).isEmpty();
    ids(string.array.any().isNot("a")).isEmpty();
    ids(string.array.any().isEmpty()).isEmpty();
    ids(string.array.any().notEmpty()).isEmpty();
  }

  @Test
  void equality() {
    insertFixture();

    ids(string.list.any().is("a")).hasContentInAnyOrder("id1");
    ids(string.list.any().is("c")).hasContentInAnyOrder("id2");
    ids(string.list.any().is("zzz")).isEmpty();

    ids(string.array.any().is("a")).hasContentInAnyOrder("id1");
    ids(string.array.any().is("c")).hasContentInAnyOrder("id2");
    ids(string.array.any().is("zzz")).isEmpty();
  }

  /** {@code isNot} on an element asks whether <em>some</em> element differs, not whether none equals. */
  @Test
  void negationIsExistential() {
    insertFixture();

    ids(string.list.any().isNot("a")).hasContentInAnyOrder("id1", "id2");
    ids(string.array.any().isNot("a")).hasContentInAnyOrder("id1", "id2");
  }

  /** An empty collection has no element, so nothing holds for one. */
  @Test
  void emptyCollectionMatchesNothing() {
    insertFixture();

    ids(string.list.any().is("")).isEmpty();
    ids(string.list.any().isNot("")).hasContentInAnyOrder("id1", "id2");
  }

  @Test
  void inAndNotIn() {
    insertFixture();

    ids(string.list.any().in("a", "c")).hasContentInAnyOrder("id1", "id2");
    ids(string.list.any().in("zzz", "yyy")).isEmpty();
    ids(string.list.any().notIn("a", "b")).hasContentInAnyOrder("id2");
  }

  @Test
  void stringOperatorsOnElement() {
    insertFixture();

    ids(string.list.any().startsWith("a")).hasContentInAnyOrder("id1");
    ids(string.list.any().endsWith("c")).hasContentInAnyOrder("id2");
    ids(string.list.any().contains("b")).hasContentInAnyOrder("id1");
  }

  /** For a collection of scalars {@code contains} asks the same question as {@code any().is}. */
  @Test
  void containsAgreesWithAny() {
    insertFixture();

    ids(string.list.contains("a")).hasContentInAnyOrder("id1");
    ids(string.list.any().is("a")).hasContentInAnyOrder("id1");
    ids(string.list.contains("zzz")).isEmpty();
    ids(string.list.any().is("zzz")).isEmpty();
  }

  /**
   * {@code contains}, {@code isEmpty} and {@code hasSize} are guarded the same way {@code any} is,
   * so an array attribute has to reach them too.
   */
  @Test
  void siblingOperatorsOverArray() {
    insertFixture();

    ids(string.array.contains("a")).hasContentInAnyOrder("id1");
    ids(string.array.isEmpty()).hasContentInAnyOrder("id3");
    ids(string.array.notEmpty()).hasContentInAnyOrder("id1", "id2");
    ids(string.array.hasSize(2)).hasContentInAnyOrder("id1");
  }

  private void insertFixture() {
    repository.insert(generator.get().withId("id1").withList("a", "b").withArray("a", "b"));
    repository.insert(generator.get().withId("id2").withList("c").withArray("c"));
    repository.insert(generator.get().withId("id3").withList().withArray());
  }

  private IterableChecker<List<String>, String> ids(StringHolderCriteria criteria) {
    return CriteriaChecker.<TypeHolder.StringHolder>ofReader(repository.find(criteria)).toList(TypeHolder.StringHolder::id);
  }

}
