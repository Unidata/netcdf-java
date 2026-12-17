/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ncml;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.dt.grid.GridDataset;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/** Test netcdf dataset in the JUnit framework. */
@NeedsCdmUnitTest
public class TestOffAggReadGridDataset {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  GridDataset gds = null;
  String location = "file:" + TestDir.cdmUnitTestDir + "conventions/cf/bora_test_agg.ncml";

  @BeforeEach
  public void setUp() {
    try {
      gds = GridDataset.open(location);
    } catch (java.net.MalformedURLException e) {
      System.out.println("bad URL error = " + e);
    } catch (IOException e) {
      System.out.println("IO error = " + e);
      e.printStackTrace();
    }
  }

  @AfterEach
  public void tearDown() throws IOException {
    if (gds != null)
      gds.close();
  }

  @Test
  public void testStructure() {
    System.out.println("gds opened = " + location + "\n" + gds);
  }
}
