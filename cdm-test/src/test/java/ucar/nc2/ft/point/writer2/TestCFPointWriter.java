/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.point.writer2;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.VariableSimpleIF;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft.FeatureDataset;
import ucar.nc2.ft.FeatureDatasetFactoryManager;
import ucar.nc2.ft.FeatureDatasetPoint;
import ucar.nc2.ft.point.TestCFPointDatasets;
import ucar.nc2.ffi.netcdf.NetcdfClibrary;
import ucar.nc2.util.CompareNetcdf2;
import ucar.nc2.write.NetcdfFileFormat;
import ucar.unidata.util.test.CheckPointFeatureDataset;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test CFPointWriter, write into nc, nc4 and nc4c (classic) files
 * C:/dev/github/thredds/cdm/target/test/tmp/stationRaggedContig.ncml.nc4
 *
 * @author caron
 * @since 4/11/12
 */
public class TestCFPointWriter {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.addAll(TestCFPointDatasets.getPointDatasets());
    result.addAll(TestCFPointDatasets.getStationDatasets());
    result.addAll(TestCFPointDatasets.getProfileDatasets());
    result.addAll(TestCFPointDatasets.getTrajectoryDatasets());
    result.addAll(TestCFPointDatasets.getStationProfileDatasets());
    result.addAll(TestCFPointDatasets.getSectionDatasets());

    return result;
  }

  private String location;
  private FeatureType ftype;
  private int countExpected;
  private final boolean show = false;

  

  // @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testWrite3col(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    CFPointWriterConfig config = CFPointWriterConfig.builder().build();
    int count = writeDataset(location, ftype, config, show, File.createTempFile("temp", null, tempFolder)); // column oriented
    System.out.printf("%s netcdf3 count=%d%n", location, count);
    assert count == countExpected : "count =" + count + " expected " + countExpected;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testWrite3(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    CFPointWriterConfig config = CFPointWriterConfig.builder().build();
    int count = writeDataset(location, ftype, config, show, File.createTempFile("temp", null, tempFolder));
    System.out.printf("%s netcdf3 count=%d%n", location, count);
    assert count == countExpected : "count =" + count + " expected " + countExpected;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testWrite4classic(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    // Ignore this test if NetCDF-4 isn't present.
    if (!NetcdfClibrary.isLibraryPresent()) {
      return;
    }

    CFPointWriterConfig config = CFPointWriterConfig.builder().setFormat(NetcdfFileFormat.NETCDF4).build();
    int count = writeDataset(location, ftype, config, show, File.createTempFile("temp", null, tempFolder));
    System.out.printf("%s netcdf4_classic count=%d%n", location, count);
    assert count == countExpected : "count =" + count + " expected " + countExpected;
  }

  // @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  @Disabled("doesnt work: coordinate axes that are members of nc4 structures")
  public void testWrite4(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    // Ignore this test if NetCDF-4 isn't present.
    if (!NetcdfClibrary.isLibraryPresent()) {
      return;
    }

    CFPointWriterConfig config = CFPointWriterConfig.builder().setFormat(NetcdfFileFormat.NETCDF4).build();
    int count = writeDataset(location, ftype, config, show, File.createTempFile("temp", null, tempFolder));
    System.out.printf("%s netcdf4 count=%d%n", location, count);
    assert count == countExpected : "count =" + count + " expected " + countExpected;
  }


  ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

  static int writeDataset(String location, FeatureType ftype, CFPointWriterConfig config, boolean show, File fileOut)
      throws IOException {
    File fileIn = new File(location);
    long start = System.currentTimeMillis();

    System.out.printf("================ TestCFPointWriter%n read %s size=%d%n write to=%s%n", fileIn.getAbsoluteFile(),
        fileIn.length(), fileOut.getAbsoluteFile());

    // open point dataset
    Formatter out = new Formatter();
    try (FeatureDataset fdataset = FeatureDatasetFactoryManager.open(ftype, location, null, out)) {
      if (fdataset == null) {
        System.out.printf("**failed on %s %n --> %s %n", location, out);
        assert false;
      }

      assert fdataset instanceof FeatureDatasetPoint;
      FeatureDatasetPoint fdpoint = (FeatureDatasetPoint) fdataset;
      int count = CFPointWriter.writeFeatureCollection(fdpoint, fileOut.getPath(), config);
      long took = System.currentTimeMillis() - start;
      System.out.printf(" nrecords written = %d took=%d msecs%n%n", count, took);

      ////////////////////////////////
      // open result
      System.out.printf(" open result dataset=%s size = %d (%f ratio out/in) %n", fileOut.getPath(), fileOut.length(),
          ((double) fileOut.length() / fileIn.length()));
      out = new Formatter();

      try (FeatureDataset result = FeatureDatasetFactoryManager.open(ftype, fileOut.getPath(), null, out)) {
        if (result == null) {
          System.out.printf(" **failed --> %n%s <--END FAIL messages%n", out);
          FeatureDatasetFactoryManager.open(ftype, fileOut.getPath(), null, out);
          assert false;
        }
        if (show) {
          System.out.printf("----------- testPointDataset getDetailInfo -----------------%n");
          result.getDetailInfo(out);
          System.out.printf("%s %n", out);
        }

        // sanity checks
        compare(fdpoint, (FeatureDatasetPoint) result);
        CheckPointFeatureDataset checker = new CheckPointFeatureDataset(location, ftype, show);
        Assertions.assertTrue(0 < checker.check(), "npoints");

      }
      return count;
    }
  }

  static final boolean failOnDataVarsDifferent = false;

  static void compare(FeatureDatasetPoint org, FeatureDatasetPoint copy) {

    FeatureType fcOrg = org.getFeatureType();
    FeatureType fcCopy = copy.getFeatureType();
    assert fcOrg == fcCopy;

    List<VariableSimpleIF> orgVars = org.getDataVariables();
    List<VariableSimpleIF> copyVars = copy.getDataVariables();
    Formatter f = new Formatter();
    boolean ok = CompareNetcdf2.compareLists(getNames(orgVars, Lists.newArrayList("profileId")),
        getNames(copyVars, Lists.newArrayList("profileId")), f);
    if (ok)
      System.out.printf("Data Vars OK%n");
    else {
      System.out.printf("Data Vars NOT OK%n %s%n", f);
      if (failOnDataVarsDifferent)
        assert false;
    }
  }

  static List<String> getNames(List<VariableSimpleIF> vars, List<String> skip) {
    List<String> result = new ArrayList<>();
    for (VariableSimpleIF v : vars) {
      if (!skip.contains(v.getShortName())) {
        result.add(v.getShortName());
        System.out.printf("  %s%n", v.getShortName());
      }
    }
    System.out.printf("%n");
    return result;
  }
}
