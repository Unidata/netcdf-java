/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.jni.netcdf;

import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.DataType;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.MAMath;
import ucar.nc2.Dimension;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;
import ucar.nc2.ffi.netcdf.NetcdfClibrary;
import ucar.nc2.write.Nc4ChunkingStrategyNone;
import ucar.nc2.write.NetcdfFileFormat;
import ucar.nc2.write.NetcdfFormatWriter;

/** Test writing multiple unlimited dimensions to netcdf4. */
public class TestNc4ExpandUnlimitedDimension {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  @BeforeEach
  public void setLibrary() {
    // Ignore this class's tests if NetCDF-4 isn't present.
    // We're using @BeforeEach because it shows these tests as being ignored.
    // @BeforeAll shows them as *non-existent*, which is not what we want.
    Assumptions.assumeTrue(NetcdfClibrary.isLibraryPresent(), "NetCDF-4 C library not present.");
  }

  @Test
  public void expandUnlimitedDimensions() throws IOException, InvalidRangeException {
    File outFile = File.createTempFile("temp", null, tempFolder);
    NetcdfFormatWriter.Builder writerb = NetcdfFormatWriter.createNewNetcdf4(NetcdfFileFormat.NETCDF4,
        outFile.getAbsolutePath(), new Nc4ChunkingStrategyNone());

    writerb.addDimension(Dimension.builder().setName("row").setIsUnlimited(true).build());
    writerb.addDimension(Dimension.builder().setName("col").setIsUnlimited(true).build());
    writerb.addVariable("table", DataType.INT, "row col");

    try (NetcdfFormatWriter writer = writerb.build()) {
      // Start with a 1x1 block. Table will look like:
      // 1
      int[] origin = new int[] {0, 0};
      int[] shape = new int[] {1, 1};
      int[] data = new int[] {1};
      writer.write("table", origin, Array.factory(DataType.INT, shape, data));

      // Add a row. Table will look like:
      // 1 _
      // 2 2
      origin = new int[] {1, 0};
      shape = new int[] {1, 2};
      data = new int[] {2, 2};
      writer.write("table", origin, Array.factory(DataType.INT, shape, data));

      // Add a column. Table will look like:
      // 1 _ 3
      // 2 2 3
      // _ _ 3
      origin = new int[] {0, 2};
      shape = new int[] {3, 1};
      data = new int[] {3, 3, 3};
      writer.write("table", origin, Array.factory(DataType.INT, shape, data));

      // Add a row. Table will look like:
      // 1 _ 3 _
      // 2 2 3 _
      // _ _ 3 _
      // 4 4 4 4
      origin = new int[] {3, 0};
      shape = new int[] {1, 4};
      data = new int[] {4, 4, 4, 4};
      writer.write("table", origin, Array.factory(DataType.INT, shape, data));

      // Add a column. Table will look like:
      // 1 _ 3 _ 5
      // 2 2 3 _ 5
      // _ _ 3 _ 5
      // 4 4 4 4 5
      // _ _ _ _ 5
      origin = new int[] {0, 4};
      shape = new int[] {5, 1};
      data = new int[] {5, 5, 5, 5, 5};
      writer.write("table", origin, Array.factory(DataType.INT, shape, data));
    } catch (IOException e) {
      if ("NetCDF: Start+count exceeds dimension bound".equals(e.getMessage())) {
        String m = String.format("This test requires netcdf-c 4.4.0+ Your version = %s", NetcdfClibrary.getVersion());
        throw new IOException(m, e);
      }
    }

    /*
     * File should look like:
     * netcdf expandUnlimitedDimensions {
     * dimensions:
     * row = UNLIMITED ; // (5 currently)
     * col = UNLIMITED ; // (5 currently)
     * variables:
     * int table(row, col) ;
     * data:
     * 
     * table =
     * {1, _, 3, _, 5},
     * {2, 2, 3, _, 5},
     * {_, _, 3, _, 5},
     * {4, 4, 4, 4, 5},
     * {_, _, _, _, 5} ;
     * }
     */

    try (NetcdfFile ncFile = NetcdfFile.open(outFile.getAbsolutePath())) {
      Variable v = ncFile.getRootGroup().findVariableLocal("table");
      Array actualVals = v.read();

      int fill = -2147483647; // See EnhanceScaleMissingImpl.NC_FILL_INT
      int[] expectedData = new int[] {1, fill, 3, fill, 5, 2, 2, 3, fill, 5, fill, fill, 3, fill, 5, 4, 4, 4, 4, 5,
          fill, fill, fill, fill, 5};
      Array expectedVals = Array.factory(DataType.INT, new int[] {5, 5}, expectedData);

      Assertions.assertTrue(MAMath.equals(expectedVals, actualVals));
    }
  }
}
