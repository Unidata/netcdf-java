/*
 * Copyright 2012-2026, UCAR/Unidata.
 * See the LICENSE file for more information.
 */

package dap4.test;

import dap4.core.util.DapConstants;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.dataset.NetcdfDataset;
import java.lang.invoke.MethodHandles;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.List;
import ucar.unidata.util.test.DapTestContainer;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * This Test uses the JUNIT Version 4 parameterized test mechanism.
 * The set of arguments for each test is encapsulated in a class
 * called TestCase. This allows for code re-use and for extending
 * tests by adding fields to the TestCase object.
 */

public class TestConstraints extends DapTestCommon implements Dap4ManifestIF {

  //////////////////////////////////////////////////
  // Constants

  // Define the input set location(s)
  protected static final String INPUTEXT = ".nc"; // note that the .dap is deliberately left off
  protected static final String INPUTQUERY = "?" + DapConstants.CHECKSUMTAG + "=false&";
  protected static final String INPUTFRAG = "#dap4";

  protected static final String BASELINEDIR = "/baselineconstraints";
  protected static final String BASELINEEXT = ".nc.ncdump";

  // Following files cannot be tested because of flaws in sequence handling
  // by the CDM code in ucar.nc2.dataset.
  protected static String[] EXCLUSIONS =
      {"test_vlen2", "test_vlen3", "test_vlen4", "test_vlen5", "test_vlen6", "test_vlen7", "test_vlen8"};

  //////////////////////////////////////////////////
  // Static Fields

  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static String resourceroot;
  public static Dap4Server server;

  static {
    server = new Dap4Server(DapTestContainer.NAME, DapTestContainer.HOST, DapTestContainer.PORT,
        DapTestContainer.D4TS_TEST_PATH);
    Dap4Server.register(true, server);
    resourceroot = getResourceRoot();
  }

  //////////////////////////////////////////////////
  // Test Case Class

  // Encapulate the arguments for each test
  static class TestCase extends TestCaseCommon {
    public String url;
    public String baseline;
    public String ce; // for debugging

    public TestCase(String name, String url, String baseline, String ce) {
      super(name);
      this.url = url;
      this.baseline = baseline;
      this.ce = ce;
    }

    // This defines how the test is reported by JUNIT.
    public String toString() {
      return this.name;
    }
  }

  //////////////////////////////////////////////////
  // Test Generator

  public static List<TestCaseCommon> defineTestCases() {
    assert (server != null);
    List<TestCaseCommon> testcases = new ArrayList<>();
    String[][] manifest = excludeNames(constraint_manifest, EXCLUSIONS);
    // Separate the manifest string into the file name and the index and the query parts
    for (String[] tuple : manifest) {
      String file = tuple[0];
      String index = tuple[1];
      String query = tuple[2]; // excluding leading '?'
      String url =
          server.getURL() + "/" + file + INPUTEXT + INPUTQUERY + DapConstants.CONSTRAINTTAG + query + INPUTFRAG;
      String baseline = resourceroot + BASELINEDIR + "/" + file + "." + index + BASELINEEXT;
      TestCase tc = new TestCase(file + "." + index, url, baseline, query);
      testcases.add(tc);
    }
    return testcases;
  }

  //////////////////////////////////////////////////
  // Test Fields

  TestCase tc;

  //////////////////////////////////////////////////
  // Constructor(s)



  //////////////////////////////////////////////////
  // Junit test method(s)

  @BeforeEach
  public void setup() {
    super.setup();
  }

  @ParameterizedTest(name = "{index}: {0}")
  @MethodSource("defineTestCases")
  public void test(TestCaseCommon tcParam) throws Exception {
    this.tc = (TestCase) tcParam;
    NetcdfDataset ncfile;
    try {
      ncfile = openDataset(tc.url);
    } catch (Exception e) {
      e.printStackTrace();
      throw new Exception("File open failed: " + tc.url, e);
    }
    assert ncfile != null;

    String datasetname = tc.name;
    String testresult = dumpdata(ncfile, datasetname);
    ncfile.close();

    // Read the baseline file(s) if they exist
    String baselinecontent = null;
    if (props.prop_baseline) {
      writefile(tc.baseline, testresult);
    } else {
      try {
        baselinecontent = readfile(tc.baseline);
      } catch (NoSuchFileException nsf) {
        Assertions.fail(tc.name + ": ***Fail: test comparison file not found: " + tc.baseline);
      }
    }
    if (props.prop_visual) {
      if (baselinecontent != null)
        visual("Input", baselinecontent);
      visual("Output", testresult);
    }
    if (!props.prop_baseline && props.prop_diff) { // compare with baseline
      System.err.println("Comparison: vs " + tc.baseline);
      Assertions.assertTrue(same(getTitle(), baselinecontent, testresult), "*** FAIL");
      System.out.println(tc.name + ": Passed");
    }
  }
}


