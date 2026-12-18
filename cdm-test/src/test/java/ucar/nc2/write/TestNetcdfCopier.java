/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.write;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test NetcdfCopier, write copy, then read back and comparing to original. */
@NeedsCdmUnitTest
public class TestNetcdfCopier {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    // unlimited dimesnion = 0
    result.add(new Object[] {TestDir.cdmUnitTestDir + "formats/netcdf3/longOffset.nc", true});
    result.add(new Object[] {TestDir.cdmUnitTestDir + "formats/grib1/radar_national.grib", true});
    result.add(new Object[] {TestDir.cdmUnitTestDir + "formats/grib2/200508041200.ngrid_gfs", true});
    result.add(new Object[] {"file:" + TestDir.cdmLocalFromTestDataDir + "point/stationData2Levels.ncml", false});

    // result.add(new Object[]{"formats/hdf4/17766010.hdf"});
    // result.add(new Object[]{"formats/dmsp/F14200307192230.n.OIS", true});

    return result;
  }

  private String filename;
  private boolean same;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void doOne(String filename, boolean same) throws IOException {
    this.filename = filename;
      this.same = same;
    File fin = new File(filename);
    File fout = File.createTempFile("temp", null, tempFolder);
    System.out.printf("Write %s %n   to %s (%s %s)%n", fin.getAbsolutePath(), fout.getAbsolutePath(), fout.exists(),
        fout.getParentFile().exists());

    try (NetcdfFile ncfileIn = ucar.nc2.dataset.NetcdfDatasets.openFile(fin.getPath(), null)) {
      NetcdfFormatWriter.Builder builder = NetcdfFormatWriter.createNewNetcdf3(fout.getPath());
      NetcdfCopier copier = NetcdfCopier.create(ncfileIn, builder);
      try (NetcdfFile ncfileOut = copier.write(null)) {
        assert new CompareNetcdf2().compare(ncfileIn, ncfileOut) == same;
      }
    }
    System.out.printf("%n");
  }

}
