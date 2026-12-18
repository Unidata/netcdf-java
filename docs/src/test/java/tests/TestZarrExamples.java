/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests;

import examples.ZarrExamples;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;

public class TestZarrExamples {

  @Test
  public void testReadZarrExample() {
    Assertions.assertThrows(FileNotFoundException.class, () -> {
      ZarrExamples.readZarrStores();
    });
  }

  @Test
  public void testImplementFilterAndProvider() {
    // just verify the example code compiles with no deprecations
    ZarrExamples.implementFilter();
    ZarrExamples.implementFilterProvider();
    ZarrExamples.implementFilterProvider2();
  }
}
