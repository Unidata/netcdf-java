/*
 * Copyright (c) 1998-2018 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.dataset;

import java.util.Formatter;
import org.apache.commons.io.filefilter.SuffixFileFilter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Compare acquireDataset with wrap(acquireFile)
 *
 * @author caron
 * @since 11/17/2015.
 */
@NeedsCdmUnitTest
public class TestDatasetWrap {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>(500);
    try {
      TestDir.actOnAllParameterized(TestDir.cdmUnitTestDir + "ft/grid", new SuffixFileFilter(".nc"), result);
    } catch (IOException e) {
      e.printStackTrace();
    }
    return result;
  }

  private DatasetUrl durl;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void doOne(String filename) throws Exception {
    durl = DatasetUrl.create(null, filename);
    try (NetcdfFile ncfile = NetcdfDataset.acquireFile(durl, null);
        NetcdfDataset ncWrap = new NetcdfDataset(ncfile, true)) {

      NetcdfDataset ncd = NetcdfDataset.acquireDataset(durl, true, null);
      System.out.println(" dataset wraps= " + durl.trueurl);

      Assertions.assertTrue(CompareNetcdf2.compareFiles(ncd, ncWrap, new Formatter()));
    }
  }
}
