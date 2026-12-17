/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.geotiff;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.unidata.geoloc.LatLonPoint;
import ucar.unidata.geoloc.LatLonRect;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import java.io.File;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * GeoTiffWriter2 writing geotiffs
 *
 * @author caron
 * @since 7/31/2014
 */
@NeedsCdmUnitTest
public class TestGeoTiffWriter2 {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;
  public static String topdir = TestDir.cdmUnitTestDir;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {topdir + "formats/dmsp/F14200307192230.n.OIS", "infraredImagery",
        new LatLonRect(LatLonPoint.create(-5, -52.0), LatLonPoint.create(25, -20.0))});

    // this fails
    // result.add(new Object[]{topdir + "formats/netcdf4/ncom_relo_fukushima_1km_tmp_2011040800_t000.nc4",
    // "surf_salt_flux", new LatLonRect(LatLonPoint.create(43, 141), 5, 5)});

    return result;
  }

  String filename, field;
  LatLonRect llbb;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testWrite(String filename, String field, LatLonRect llbb) throws IOException {
    this.filename = filename;
      this.field = field;
      this.llbb = llbb;
    String fileOut = File.createTempFile("temp", null, tempFolder).getAbsolutePath();

    try (GeoTiffWriter2 writer = new GeoTiffWriter2(fileOut)) {
      writer.writeGrid(filename, field, 0, 0, true, llbb);
    }

    // read it back in
    try (GeoTiff geotiff = new GeoTiff(fileOut)) {
      geotiff.read();
      System.out.println("geotiff read in = " + geotiff.showInfo());
      // geotiff.testReadData();
    }
  }
}
