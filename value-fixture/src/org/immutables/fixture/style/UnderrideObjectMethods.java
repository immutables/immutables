package org.immutables.fixture.style;

import org.immutables.value.Value;

@Value.Style(underrideEquals = "equalTo", underrideHashCode = "hash", underrideToString = "stringify")
@Value.Immutable
@Value.Modifiable
public interface UnderrideObjectMethods {
  int a();

  default String stringify() {
    return "%%%";
  }
  static String stringify(String... values) {
    return String.join(",", values);
  }
  default int hash() {
    return -1;
  }
  default boolean equalTo(UnderrideObjectMethods b) {
    return this == b;
  }

  @Value.Style(underrideToString = "stringify")
  @Value.Immutable
  interface VarargsUnderride {
    static String stringify(VarargsUnderride... values) {
      return "values=" + values.length;
    }
  }

  @Value.Style(underrideEquals = "equalTo", underrideHashCode = "hash", underrideToString = "stringify")
  @Value.Immutable
  @Value.Modifiable
  interface StaticUnderride {
    static String stringify(StaticUnderride a) {
      return "!!!";
    }
    static int hash(StaticUnderride a) {
      return -2;
    }
    static boolean equalTo(StaticUnderride a, StaticUnderride b) {
      return a == b;
    }
  }

  @Value.Style(underrideEquals = "equalTo")
  @Value.Immutable(intern = true)
  interface InternUnderride {
    int d();
    static boolean equalTo(InternUnderride a, InternUnderride b) {
      return a == b;
    }
  }
}
