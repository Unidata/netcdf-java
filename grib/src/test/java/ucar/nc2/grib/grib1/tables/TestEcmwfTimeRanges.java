/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.grib.grib1.tables;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import ucar.nc2.grib.GribStatType;
import ucar.nc2.grib.grib1.Grib1SectionProductDefinition;

public class TestEcmwfTimeRanges {
  private final Grib1Customizer customizer = Grib1Customizer.factory(98, 0, 128, null);

  @Test
  public void dailyAverageUsesTheForecastUnit() {
    assertInterval(128, 6, 12, 3, 1, 6, 60);
    assertInterval(128, 1, 2, 3, 10, 1, 18);
    assertInterval(128, 6, 12, 1, 1, 6, 12);

    customizer.setTimeUnitConverter(unit -> unit == 192 ? 10 : unit);
    assertInterval(128, 1, 2, 3, 192, 1, 18);
    assertEquals(GribStatType.Average, customizer.getStatType(128));
    assertTrue(customizer.getTimeTypeName(128).contains("24 hours"));
  }

  @Test
  public void consecutiveAverageCoversEveryInterval() {
    assertInterval(130, 6, 12, 3, 1, 6, 24);
    assertInterval(130, 6, 12, 1, 1, 6, 12);
    assertEquals(GribStatType.Average, customizer.getStatType(130));
    assertTrue(customizer.getTimeTypeName(130).contains("consecutive"));
  }

  @Test
  public void rejectsInvalidAverageRanges() {
    assertThrows(IllegalArgumentException.class, () -> customizer.getParamTime(pds(128, 6, 12, 0, 1)));
    assertThrows(IllegalArgumentException.class, () -> customizer.getParamTime(pds(130, 12, 6, 3, 1)));
    assertThrows(IllegalArgumentException.class, () -> customizer.getParamTime(pds(128, 6, 12, 3, 3)));
  }

  private void assertInterval(int code, int p1, int p2, int n, int unit, int start, int end) {
    assertArrayEquals(new int[] {start, end}, customizer.getParamTime(pds(code, p1, p2, n, unit)).getInterval());
  }

  private static Grib1SectionProductDefinition pds(int code, int p1, int p2, int n, int unit) {
    byte[] bytes = new byte[28];
    bytes[17] = (byte) unit;
    bytes[18] = (byte) p1;
    bytes[19] = (byte) p2;
    bytes[20] = (byte) code;
    bytes[22] = (byte) n;
    return new Grib1SectionProductDefinition(bytes);
  }
}
