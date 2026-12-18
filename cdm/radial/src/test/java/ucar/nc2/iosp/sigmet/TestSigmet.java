/*
 * Copyright (c) 2014-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.sigmet;

import org.apache.commons.io.filefilter.WildcardFileFilter;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Created by rmay on 3/28/14.
 */
@NeedsCdmUnitTest
public class TestSigmet {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  String filename;

  public static Collection<Object[]> getTestParameters() throws IOException {
    final Collection<Object[]> filenames = new ArrayList<>();

    try {
      TestDir.actOnAll(TestDir.cdmUnitTestDir + "formats/sigmet/", new WildcardFileFilter("*IRIS"), new TestDir.Act() {
        public int doAct(String filename) throws IOException {
          filenames.add(new Object[] {filename});
          return 1;
        }
      }, true);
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



  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testOpen(String filename) throws IOException {
    this.filename = filename;
    try (NetcdfFile nc = NetcdfFiles.open(filename)) {

    }
  }
}
