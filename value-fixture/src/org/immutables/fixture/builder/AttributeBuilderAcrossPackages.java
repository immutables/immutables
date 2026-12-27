package org.immutables.fixture.builder;

import org.immutables.fixture.style.LoweredVisibility;
import org.immutables.value.Value;

// for #1501: attributeBuilderDetection reaches the same normalization as deepImmutablesDetection
@Value.Immutable
@Value.Style(attributeBuilderDetection = true)
public interface AttributeBuilderAcrossPackages {
  LoweredVisibility hidden();
}
