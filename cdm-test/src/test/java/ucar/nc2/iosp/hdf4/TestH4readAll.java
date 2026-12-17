/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.hdf4;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.util.DebugFlagsImpl;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Read all hdf4 files in cdmUnitTestDir + "formats/hdf4/"
 *
 * @author caron
 */
@NeedsCdmUnitTest
public class TestH4readAll {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  static private String testDir = TestDir.cdmUnitTestDir + "formats/hdf4/";

  @AfterAll
  public static void after() {
    H4header.setDebugFlags(new DebugFlagsImpl("")); // make sure debug flags are off
  }

  public static Collection<Object[]> getTestParameters() throws IOException {
    Collection<Object[]> filenames = new ArrayList<>();

    try {
      TestDir.actOnAllParameterized(testDir, new H4FileFilter(), filenames);
      // TestDir.actOnAllParameterized("D:/hdf4/" , new H4FileFilter(), filenames);
    } catch (IOException e) {
      // JUnit *always* executes a test class's method, even if it won't subsequently run the class's tests
      // due to an @Category exclusion. Therefore, we must not let it throw an exception, or else we'll get a build
      // failure. Instead, we return a collection containing a nonsense value (to wit, the exception message).
      //
      // Naturally, if we execute a test using that nonsense value, it'll fail. That's fine; we need to deal with the
      // root cause. However, it is more likely that the exception occurred because "!isCdmUnitTestDirAvailable", and
      // as a result, all NeedsCdmUnitTest tests will be excluded.
      filenames.add(new Object[] {e.getMessage()});
    }

    return filenames;
  }

  String filename;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void readAll(String filename) throws IOException {
    this.filename = filename;
    TestDir.readAll(filename);
  }

  static class H4FileFilter implements java.io.FileFilter {
    public boolean accept(File pathname) {
      return pathname.getName().endsWith(".hdf") || pathname.getName().endsWith(".eos")
          || pathname.getName().endsWith(".h4");
    }
  }
}
