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

    List<Object[]> result = new ArrayList<>(500);
    result.add(new Object[] {datadir + "formats/gini/n0r_20041013_1852-compress", false}); //
    result.add(new Object[] {datadir + "formats/gini/ntp_20041206_2154", true}); //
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

