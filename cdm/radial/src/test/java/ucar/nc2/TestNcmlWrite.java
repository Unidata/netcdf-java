/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.dataset.DatasetUrl;
import ucar.unidata.util.test.CompareNcml;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

import java.io.File;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Read dataset, write NcML, compare results. */
@NeedsCdmUnitTest
public class TestNcmlWrite {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    String datadir = TestDir.cdmUnitTestDir;

    List<Object[]> result = new ArrayList<>();
    result.add(new Object[] {datadir + "formats/nexrad/level2/6500KHGX20000610_000110", false});
    result.add(new Object[] {datadir + "formats/nexrad/level2/Level2_KYUX_20060527_2335.ar2v", true});
    return result;
  }

  /////////////////////////////////////////////////////////////
  private final boolean showFiles = true;
  private boolean compareData;
  private DatasetUrl durl;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void compareNcML(String location, boolean compareData) throws IOException {
    this.durl = DatasetUrl.findDatasetUrl(location);
      this.compareData = compareData;
    new CompareNcml(tempFolder.toPath(), durl, compareData, showFiles);
  }

}

