/*
 * Copyright (c) 2023-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.jni.netcdf;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ucar.nc2.Attribute;
import java.io.IOException;
import ucar.nc2.ffi.netcdf.NetcdfClibrary;

public class TestNc4Iosp {

  @BeforeEach
  public void checkLibrary() {
    Assumptions.assumeTrue(NetcdfClibrary.isLibraryPresent(), "Netcdf-4 C library not present");
  }

  @Test
  public void flushInDefineMode() throws IOException {
    Nc4Iosp nc4Iosp = new Nc4Iosp();
    nc4Iosp.flush();
  }

  @Test
  public void updateAttribute() throws IOException {
    Nc4Iosp nc4Iosp = new Nc4Iosp();
    nc4Iosp.updateAttribute(null, new Attribute("foo", "bar"));
  }
}
