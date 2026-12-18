/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.point.standard;

import java.io.IOException;
import java.util.Formatter;
import org.junit.jupiter.api.Test;
import ucar.nc2.NetcdfFile;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

@NeedsCdmUnitTest
public class TestTableAnalyzer {

  static void doit(String filename) throws IOException {
    filename = TestDir.cdmUnitTestDir + filename;
    System.out.println(filename);
    try (NetcdfDataset ncd = ucar.nc2.dataset.NetcdfDatasets.openDataset(filename, true, -1, null,
        NetcdfFile.IOSP_MESSAGE_ADD_RECORD_STRUCTURE)) {
      TableAnalyzer csa = TableAnalyzer.factory(null, null, ncd);
      csa.getDetailInfo(new Formatter(System.out));
      System.out.println("%n-----------------");
    }
  }

  @Test
  public void testStuff() throws IOException {
    doit("ncss/point_features/metar/Surface_METAR_20130823_0000.nc");
    doit("ncss/point_features/windProfilers/20131101/PROFILER_wind_06min_20131101_2348.nc");

    // LOOK add all in directory
    // doAll("cfPoint/");
  }


}
