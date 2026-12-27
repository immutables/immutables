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
import org.immutables.criteria.reflect.MemberExtractor;

import javax.annotation.Nullable;
import java.lang.reflect.Array;
import java.lang.reflect.Member;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

class ReflectionExtractor implements PathExtractor {

  private final MemberExtractor extractor;

  ReflectionExtractor() {
    this.extractor = new UnwrapOptional(new NullSafe(MemberExtractor.ofReflection()));
  }

  @Override
  @Nullable
  public Object extract(Path path, Object instance) {
    Objects.requireNonNull(path, "path");

    Object result = instance;

    for (Member member: path.members()) {
      result = extractor.extract(member, result);
      if (result == null) {
        return null;
      }
    }

    return result;
  }

  @Override
  public List<Object> extractAll(Path path, Object instance) {
    Objects.requireNonNull(path, "path");

    List<Object> current = Collections.singletonList(instance);

    for (Member member: path.members()) {
      List<Object> next = new ArrayList<>();
      for (Object value: current) {
        // the member belongs to the elements, not to the collection
        for (Object owner: elementsOf(value)) {
          Object extracted = extractor.extract(member, owner);
          if (extracted != null) {
            next.add(extracted);
          }
        }
      }
      current = next;
    }

    // the leaf may be an array itself
    List<Object> values = new ArrayList<>();
    for (Object value: current) {
      for (Object element: elementsOf(value)) {
        if (element != null) {
          values.add(element);
        }
      }
    }

    return values;
  }

  /** Elements of {@code value} when it is an array or {@link Iterable}, otherwise {@code value} alone. */
  private static Iterable<Object> elementsOf(@Nullable Object value) {
    if (value instanceof Iterable) {
      @SuppressWarnings("unchecked")
      Iterable<Object> iterable = (Iterable<Object>) value;
      return iterable;
    }

    if (value instanceof Object[]) {
      return Arrays.asList((Object[]) value);
    }

    // a primitive array is not an Object[]
    if (value != null && value.getClass().isArray()) {
      int length = Array.getLength(value);
      List<Object> elements = new ArrayList<>(length);
      for (int i = 0; i < length; i++) {
        elements.add(Array.get(value, i));
      }
      return elements;
    }

    return Collections.singletonList(value);
  }

  private static class NullSafe implements MemberExtractor {
    private final MemberExtractor delegate;

    private NullSafe(MemberExtractor delegate) {
      this.delegate = delegate;
    }

    @Override
    public Object extract(Member member, Object instance) {
      return instance != null ? delegate.extract(member, instance) : null;
    }
  }

  private static class UnwrapOptional implements MemberExtractor {

    private final MemberExtractor delegate;

    private UnwrapOptional(MemberExtractor delegate) {
      this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Object extract(Member member, Object instance) {
      Object maybeOptional = delegate.extract(member, instance);
      if ((maybeOptional instanceof Optional)) {
        return  ((Optional) maybeOptional).orElse(null);
      }

      if (maybeOptional instanceof com.google.common.base.Optional) {
        return ((com.google.common.base.Optional) maybeOptional).orNull();
      }
      return maybeOptional;
    }
  }

}
