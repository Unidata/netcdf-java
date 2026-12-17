/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.stream;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.NetcdfFile;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.TestDir;

import java.io.File;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test {@link NcStreamWriter} */
public class TestNcStreamWriter {

  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>(500);
    result.add(new Object[] {TestDir.cdmLocalTestDataDir + "testWrite.nc"});
    result.add(new Object[] {TestDir.cdmLocalTestDataDir + "testStructures.nc"});
    result.add(new Object[] {TestDir.cdmLocalTestDataDir + "testNestedGroups.ncml"});
    return result;
  }

  private String filename;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void writeNcStream(String filename) throws IOException, InvalidRangeException {
    this.filename = filename;
    String outFile = File.createTempFile("temp", null, tempFolder).getAbsolutePath();
    try (NetcdfFile ncfile = NetcdfDatasets.openFile(filename, null)) {
      NcStreamWriter writer = new NcStreamWriter(ncfile, null);
      try (OutputStream fos = new BufferedOutputStream(new FileOutputStream(outFile), 50 * 1000)) {
        writer.streamAll(fos);
      }
      // read it back in and compare to original.
      try (NetcdfFile copy = NetcdfDatasets.openFile(outFile, null)) {
        Formatter errs = new Formatter();
        CompareNetcdf2 compare = new CompareNetcdf2(errs, true, true, true);
        boolean ok = compare.compare(ncfile, copy);
        if (!ok) {
          System.out.printf("FAIL %s%n", errs);
          fail();
        }
      }
    }
  }

}
