/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests.netcdfJava;

import examples.netcdfJava.netcdf4ClibraryTutorial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ucar.ma2.InvalidRangeException;

import java.io.IOException;

public class Testnetcdf4ClibraryTutorial {

  @Test
  public void testWritingcdf() {
    // test open success
    Assertions.assertThrows(NullPointerException.class, () -> {
      netcdf4ClibraryTutorial.writingcdf(null, 0, false, null, "locationAsString", null, null);
    });
  }

  @Test
  public void testChunkingOverride() {
    netcdf4ClibraryTutorial.chunkingOverride(0, false);
  }

}
