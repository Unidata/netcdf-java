/* Copyright Unidata */
package ucar.nc2.ft.coverage;

import com.google.common.collect.Lists;
import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.nc2.dt.grid.GridDataset;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.ft2.coverage.writer.CFGridCoverageWriter;
import ucar.nc2.grib.collection.Grib;
import ucar.nc2.write.NetcdfFormatWriter;
import ucar.unidata.geoloc.LatLonPoint;
import ucar.unidata.geoloc.LatLonRect;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/** Test Coverage Cross-Seam subsetting by writing a file. */
public class TestCoverageCrossSeamWriteFile {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  @NeedsCdmUnitTest
  public void testSubsetDt() throws Exception { // try a subset without crossing the seam
    String filename = TestDir.cdmUnitTestDir + "ft/grid/GFS_Global_onedeg_20081229_1800.grib2.nc";
    System.out.printf("open %s%n", filename);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      String covName = "Pressure_surface";
      Coverage coverage = gcs.findCoverage(covName);
      Assertions.assertNotNull(coverage, covName);

      CoverageCoordSys cs = coverage.getCoordSys();
      Assertions.assertNotNull(cs, "coordSys");
      System.out.printf(" org coverage shape=%s%n", Arrays.toString(cs.getShape()));

      HorizCoordSys hcs = cs.getHorizCoordSys();
      Assertions.assertNotNull(hcs, "HorizCoordSys");

      LatLonRect bbox = new LatLonRect(LatLonPoint.create(10.0, 40.0), 50.0, 120.0);
      writeTestFile(gcs, coverage, bbox, new int[] {1, 51, 121});
    }
  }

  @Test
  @NeedsCdmUnitTest
  public void testCrossLongitudeSeamDt() throws Exception {
    String filename = TestDir.cdmUnitTestDir + "ft/grid/GFS_Global_onedeg_20081229_1800.grib2.nc";
    System.out.printf("open %s%n", filename);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      String covName = "Pressure_surface";
      Coverage coverage = gcs.findCoverage(covName);
      Assertions.assertNotNull(coverage, covName);

      CoverageCoordSys cs = coverage.getCoordSys();
      Assertions.assertNotNull(cs, "coordSys");
      System.out.printf(" org coverage shape=%s%n", Arrays.toString(cs.getShape()));

      HorizCoordSys hcs = cs.getHorizCoordSys();
      Assertions.assertNotNull(hcs, "HorizCoordSys");

      LatLonRect bbox = new LatLonRect(LatLonPoint.create(40.0, -100.0), 10.0, 120.0);
      writeTestFile(gcs, coverage, bbox, new int[] {1, 11, 121});
    }
  }


  @Test
  @NeedsCdmUnitTest
  public void testCrossLongitudeSeamGrib() throws Exception {
    String filename = TestDir.cdmUnitTestDir + "tds/ncep/GFS_Global_0p5deg_20100913_0000.grib2";
    System.out.printf("open %s%n", filename);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      String gribId = "VAR_2-0-0_L1";
      Coverage coverage = gcs.findCoverageByAttribute(Grib.VARIABLE_ID_ATTNAME, gribId); // Land_cover_0__sea_1__land_surface
      Assertions.assertNotNull(coverage, gribId);

      CoverageCoordSys cs = coverage.getCoordSys();
      Assertions.assertNotNull(cs, "coordSys");
      System.out.printf(" org coverage shape=%s%n", Arrays.toString(cs.getShape()));

      HorizCoordSys hcs = cs.getHorizCoordSys();
      Assertions.assertNotNull(hcs, "HorizCoordSys");
      Assertions.assertEquals(3, cs.getShape().length, "rank");

      LatLonRect bbox = new LatLonRect(LatLonPoint.create(40.0, -100.0), 10.0, 120.0);
      writeTestFile(gcs, coverage, bbox, new int[] {1, 21, 241});
    }
  }

  @TempDir
  public File tempFolder;

  private void writeTestFile(CoverageCollection coverageDataset, Coverage coverage, LatLonRect bbox,
      int[] expectedShape) throws IOException, InvalidRangeException {
    String covName = coverage.getName();
    File tempFile = File.createTempFile("temp", null, tempFolder);
    System.out.printf(" write %s to %s%n", covName, tempFile.getAbsolutePath());

    SubsetParams params = new SubsetParams().set(SubsetParams.latlonBB, bbox).set(SubsetParams.timePresent, true);
    System.out.printf("params=%s%n", params);

    NetcdfFormatWriter.Builder writer = NetcdfFormatWriter.createNewNetcdf3(tempFile.getPath());
    CFGridCoverageWriter.Result result =
        CFGridCoverageWriter.write(coverageDataset, Lists.newArrayList(covName), params, false, writer, -1);
    if (!result.wasWritten())
      throw new InvalidRangeException("Request failed: " + result.getErrorMessage());

    // open the new file as a Coverage
    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(tempFile.getPath())) {
      Assertions.assertNotNull(cc, tempFile.getPath());
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection cd2 = cc.getCoverageCollections().get(0);

      Coverage coverage2 = cd2.findCoverage(covName);
      Assertions.assertNotNull(coverage2, covName);

      CoverageCoordSys gcs2 = coverage2.getCoordSys();
      System.out.printf(" data cs shape=%s%n", Arrays.toString(gcs2.getShape()));
      System.out.printf(" expected shape=%s%n", Arrays.toString(expectedShape));
      Assertions.assertArrayEquals(expectedShape, gcs2.getShape(), "expected data shape");
    }

    // open the new file as a Grid
    try (GridDataset gds = GridDataset.open(tempFile.getPath())) {
      Assertions.assertNotNull(gds, tempFile.getPath());
      Assertions.assertNotNull(gds.findGridByName(covName), covName);
    }

    // open the file as old style Grid
    try (NetcdfDataset nf = NetcdfDatasets.openDataset(tempFile.getPath())) {
      ucar.nc2.dt.grid.GridDataset dtDataset = new ucar.nc2.dt.grid.GridDataset(nf);
      Assertions.assertNotNull(dtDataset.findGridByName(covName), covName);
    }
  }
}
