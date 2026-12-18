/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib;

import static org.junit.jupiter.api.Assertions.fail;
import com.google.common.collect.ImmutableList;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Formatter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Compare objects in Gribiosp with and without builders. */
@NeedsCdmUnitTest
public class TestGribCompareBuilders {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private static List<String> testDirs = ImmutableList.of("../grib/src/test/data/");
  // TODO refactor this framework: need a way to pass in compareData, these files are too big.
  // , TestDir.cdmUnitTestDir + "/formats/grib1", TestDir.cdmUnitTestDir + "/formats/grib2");

  public static Collection<Object[]> getTestParameters() {
    Collection<Object[]> filenames = new ArrayList<>();
    // TODO look into this test
    final String ignoredTest = "GFS_Global_onedeg_20220627.TotalPrecip.Out24hrs.grib2";
    try {
      for (String dir : testDirs) {
        TestDir.actOnAllParameterized(dir,
            (file) -> (file.getPath().endsWith(".grb") || file.getPath().endsWith(".grib1")
                || file.getPath().endsWith(".grib2") || file.getPath().endsWith(".grb2"))
                && !file.getName().equals(ignoredTest),
            filenames, true);
      }
    } catch (IOException e) {
      logger.warn("Failed to add directory", e);
    }
    return filenames;
  }

  private String filename;



  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void compareWithBuilder(String filename) throws IOException {
    this.filename = filename;
    System.out.printf("TestBuilders on %s%n", filename);
    try (NetcdfFile org = NetcdfFile.open(filename)) {
      try (NetcdfFile withBuilder = NetcdfFiles.open(filename)) {
        Formatter f = new Formatter();
        CompareNetcdf2 compare = new CompareNetcdf2(f);
        if (!compare.compare(org, withBuilder, null)) {
          System.out.printf("Compare %s%n%s%n", filename, f);
          fail();
        }
      }
    }
  }
}

