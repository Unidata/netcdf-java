/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.dt.grid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test forms of the URL in our file opening classes
 *
 * @author caron
 * @since 3/10/2015
 */
@NeedsCdmUnitTest
public class TestUrlForms {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private static String testfile = TestDir.cdmUnitTestDir + "conventions/avhrr/amsr-avhrr-v2.20040729.nc";

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {testfile});
    result.add(new Object[] {"/" + testfile});
    result.add(new Object[] {"file:" + testfile});
    result.add(new Object[] {"file:/" + testfile});

    return result;
  }

  String name;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void openNetcdfFile(String name) throws Exception {
    try (NetcdfFile ncfile = NetcdfFiles.open(name)) {
      assert true;
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void openNetcdfDataset(String name) throws Exception {
    try (NetcdfDataset ncd = NetcdfDatasets.openDataset(name)) {
      assert true;
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void openGridDataset(String name) throws Exception {
    try (GridDataset ncd = GridDataset.open(name)) {
      assert true;
    }
  }


}
