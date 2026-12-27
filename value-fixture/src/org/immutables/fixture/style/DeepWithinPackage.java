package org.immutables.fixture.style;

import org.immutables.value.Value;

// for #1501: same package as LoweredVisibility, so the attribute stays normalized
@Value.Immutable
@Value.Style(deepImmutablesDetection = true)
public interface DeepWithinPackage {
  LoweredVisibility hidden();
}
