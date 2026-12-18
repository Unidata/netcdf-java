/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.jni.netcdf;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.ArrayFloat;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.MAMath;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFileSubclass;
import ucar.nc2.NetcdfFileWriter;
import ucar.nc2.Variable;
import ucar.nc2.ffi.netcdf.NetcdfClibrary;
import ucar.nc2.iosp.NCheader;
import ucar.nc2.write.Ncdump;
import ucar.unidata.io.RandomAccessFile;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.UnitTestCommon;
import ucar.unidata.util.test.category.NeedsContentRoot;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/**
 * Test Reading of CDF-5 files using JNI netcdf-4 iosp
 */
@NeedsContentRoot
public class TestCDF5Reading extends UnitTestCommon {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final ArrayFloat.D1 BASELINE;

  static {
    BASELINE = new ArrayFloat.D1(3);
    BASELINE.set(0, -3.4028235E38F);
    BASELINE.set(1, 3.4028235E38F);
    BASELINE.set(2, Float.NEGATIVE_INFINITY);
  }

  @BeforeEach
  public void setLibrary() {
    // Ignore this class's tests if NetCDF-4 isn't present.
    // We're using @BeforeEach because it shows these tests as being ignored.
    // @BeforeAll shows them as *non-existent*, which is not what we want.
    Assumptions.assumeTrue(NetcdfClibrary.isLibraryPresent(), "NetCDF-4 C library not present.");
  }

  @Test
  public void testReadSubsection() throws IOException, InvalidRangeException {
    String location = canonjoin(TestDir.cdmTestDataDir, "thredds/public/testdata/nc_test_cdf5.nc");
    try (RandomAccessFile raf = RandomAccessFile.acquire(location)) {
      // Verify that this is a netcdf-5 file
      int format = NCheader.checkFileType(raf);
      Assertions.assertTrue(format == NCheader.NC_FORMAT_64BIT_DATA, "Fail: file format is not CDF-5");
    }
    try (NetcdfFile jni = openJni(location)) {
      jni.setLocation(location + " (jni)");
      Array data = read(jni, "f4", "0:2");
      Assertions.assertTrue(MAMath.nearlyEquals(data, BASELINE), "***Fail: data mismatch");
      System.err.println("***Pass");
    }
  }

  private Array read(NetcdfFile ncfile, String vname, String section) throws IOException, InvalidRangeException {
    Variable v = ncfile.findVariable(vname);
    assert v != null;
    return v.read(section);
  }

  private NetcdfFile openJni(String location) throws IOException {
    Nc4Iosp iosp = new Nc4Iosp(NetcdfFileWriter.Version.netcdf4);
    NetcdfFile ncfile = new NetcdfFileSubclass(iosp, location);
    RandomAccessFile raf = new RandomAccessFile(location, "r");
    iosp.open(raf, ncfile, null);
    return ncfile;
  }

}
