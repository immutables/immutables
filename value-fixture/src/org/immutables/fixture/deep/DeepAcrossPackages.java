package org.immutables.fixture.deep;

import org.immutables.fixture.style.LoweredVisibility;
import org.immutables.value.Value;

// for #1501: the implementation of LoweredVisibility is package-private in another package,
// so this one cannot name it
@Value.Immutable
@Value.Style(deepImmutablesDetection = true)
public interface DeepAcrossPackages {
  LoweredVisibility hidden();
}
