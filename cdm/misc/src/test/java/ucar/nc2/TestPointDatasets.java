/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.constants.FeatureType;
import ucar.unidata.util.test.CheckPointFeatureDataset;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
@NeedsCdmUnitTest
public class TestPointDatasets {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    String datadir = TestDir.cdmUnitTestDir;

    List<Object[]> result = new ArrayList<>(500);
    // nldn
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/point/200929100.ingest", FeatureType.POINT, 1165});
    // uspln
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/point/uspln_20061023.18", FeatureType.POINT, 3483});

    return result;
  }

  String location;
  FeatureType ftype;
  int countExpected;
  boolean show = false;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void checkPointFeatureDataset(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    CheckPointFeatureDataset checker = new CheckPointFeatureDataset(location, ftype, show);
    Assertions.assertEquals(countExpected, checker.check(), "npoints");
  }
}

