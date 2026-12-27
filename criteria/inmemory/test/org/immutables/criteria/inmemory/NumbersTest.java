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

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.immutables.check.Checkers.check;

class NumbersTest {

  @Test
  void scaleIsNotPartOfTheValue() {
    check(Numbers.equal(new BigDecimal("2.00"), new BigDecimal("2")));
    check(Numbers.equal(new BigDecimal("2"), new BigDecimal("2.000")));
    check(Numbers.compare(new BigDecimal("2.00"), new BigDecimal("2"))).is(0);
    check(!Numbers.equal(new BigDecimal("2.01"), new BigDecimal("2")));
  }

  @Test
  void acrossTypes() {
    check(Numbers.equal(2, new BigDecimal("2.00")));
    check(Numbers.equal(2L, 2));
    check(Numbers.equal((byte) 2, (short) 2));
    check(Numbers.equal(2.0d, 2));
    check(Numbers.equal(BigInteger.valueOf(2), new BigDecimal("2.0")));
    check(!Numbers.equal(2, 3L));
  }

  /**
   * Through the float's own representation: widening {@code 0.1f} to a double would compare
   * {@code 0.10000000149011612}.
   */
  @Test
  void floatKeepsItsOwnValue() {
    check(Numbers.equal(0.1f, new BigDecimal("0.1")));
    check(Numbers.equal(0.1d, new BigDecimal("0.1")));
  }

  @Test
  void ordering() {
    check(Numbers.compare(2, 3)).is(-1);
    check(Numbers.compare(3, 2)).is(1);
    check(Numbers.compare(new BigDecimal("2.5"), 3L)).is(-1);
    check(Numbers.compare(3L, new BigDecimal("2.5"))).is(1);
  }

  /**
   * No exact decimal value, so the comparison falls back to the double one. NaN is equal to
   * itself there, as {@link Double#equals(Object)} has it.
   */
  @Test
  void withoutAnExactValue() {
    check(Numbers.equal(Double.NaN, Double.NaN));
    check(!Numbers.equal(Double.NaN, 1));
    check(Numbers.equal(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY));
    check(!Numbers.equal(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY));
    check(Numbers.compare(Double.POSITIVE_INFINITY, 1)).is(1);
    check(Numbers.compare(Double.NEGATIVE_INFINITY, 1)).is(-1);
  }

  /**
   * Both have identity equality, so {@link Object#equals} never calls two of them equal.
   */
  @Test
  void atomics() {
    check(Numbers.equal(new AtomicInteger(2), new AtomicInteger(2)));
    check(Numbers.equal(new AtomicLong(2), new BigDecimal("2.00")));
    check(!Numbers.equal(new AtomicInteger(2), new AtomicInteger(3)));
  }
}
