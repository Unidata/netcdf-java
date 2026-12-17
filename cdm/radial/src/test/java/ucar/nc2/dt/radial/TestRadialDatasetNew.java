/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.dt.radial;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.dt.*;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft.FeatureDatasetFactoryManager;
import ucar.nc2.time.CalendarDate;
import ucar.nc2.time.CalendarPeriod;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import java.util.Collection;
import java.util.Formatter;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test radial datasets in the JUnit framework. */
@NeedsCdmUnitTest
public class TestRadialDatasetNew {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static Collection params() {
    Object[][] data = new Object[][] {
        {"formats/nexrad/level3/N0R_20041119_2147", CalendarDate.of(null, 2004, 11, 19, 21, 47, 44),
            CalendarDate.of(null, 2004, 11, 19, 21, 47, 44)},
        {"formats/dorade/swp.1020511015815.SP0L.573.1.2_SUR_v1",
            CalendarDate.of(null, 2002, 5, 11, 1, 58, 15).add(573, CalendarPeriod.Field.Millisec),
            CalendarDate.of(null, 2002, 5, 11, 1, 59, 5).add(687, CalendarPeriod.Field.Millisec)}};
    return Arrays.asList(data);
  }

    public String filename;

    public CalendarDate start;

    public CalendarDate end;

  @ParameterizedTest(name = "{0}")
  @MethodSource("params")
  public void testDates(String filenameParam, CalendarDate startParam, CalendarDate endParam) throws IOException {
    this.filename = filenameParam;
  this.start = startParam;
  this.end = endParam;
    String fullpath = TestDir.cdmUnitTestDir + filename;
    Formatter errlog = new Formatter();
    RadialDatasetSweep rds =
        (RadialDatasetSweep) FeatureDatasetFactoryManager.open(FeatureType.RADIAL, fullpath, null, errlog);

    Assertions.assertEquals(start, rds.getCalendarDateStart());
    Assertions.assertEquals(end, rds.getCalendarDateEnd());
  }
}
