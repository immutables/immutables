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

package org.immutables.criteria.inmemory;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Compares numbers by value, across types and scales.
 *
 * <p>{@link Object#equals} compares the representation instead: {@code BigDecimal} is equal only
 * at the same scale, and numbers of different types are never equal. A database compares the
 * value, so a backend which mirrors one has to do the same or return a different result-set for
 * the same criterion.
 */
final class Numbers {

  private Numbers() {}

  /**
   * Whether both numbers hold the same value, whatever their type or scale.
   */
  static boolean equal(Number left, Number right) {
    return compare(left, right) == 0;
  }

  /**
   * Negative, zero or positive as {@code left} is less than, equal to or greater than
   * {@code right}.
   */
  static int compare(Number left, Number right) {
    BigDecimal leftDecimal = toBigDecimal(left);
    BigDecimal rightDecimal = toBigDecimal(right);

    if (leftDecimal == null || rightDecimal == null) {
      // infinity, NaN, or a Number implementation with no exact decimal value. Double.compare
      // orders those rather than throwing, and calls NaN equal to itself as equals() does
      return Double.compare(left.doubleValue(), right.doubleValue());
    }

    return leftDecimal.compareTo(rightDecimal);
  }

  /**
   * Exact decimal value of {@code number}, or {@code null} when it has none.
   */
  @Nullable
  private static BigDecimal toBigDecimal(Number number) {
    if (number instanceof BigDecimal) {
      return (BigDecimal) number;
    }

    if (number instanceof BigInteger) {
      return new BigDecimal((BigInteger) number);
    }

    if (number instanceof Byte || number instanceof Short || number instanceof Integer
            || number instanceof Long || number instanceof AtomicInteger || number instanceof AtomicLong) {
      return BigDecimal.valueOf(number.longValue());
    }

    if (number instanceof Float) {
      // through the float's own shortest representation: widening 0.1f to a double first would
      // compare 0.10000000149011612 instead
      float value = number.floatValue();
      return Float.isFinite(value) ? new BigDecimal(Float.toString(value)) : null;
    }

    if (number instanceof Double) {
      double value = number.doubleValue();
      return Double.isFinite(value) ? BigDecimal.valueOf(value) : null;
    }

    return null;
  }
}
