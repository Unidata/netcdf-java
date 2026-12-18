/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib.grib1.tables;

import org.junit.jupiter.api.Test;

public class TestGrib1Customizer {

  @Test
  public void testStuff() {
    Grib1Customizer cust = new Grib1Customizer(0, null);
    String units = cust.getLevelUnits(110);
    assert units != null;
  }

}
