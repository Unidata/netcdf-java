/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.ft.coverage;

import static com.google.common.truth.Truth.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.IndexIterator;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.time.CalendarDate;
import ucar.nc2.time.CalendarDateRange;
import ucar.nc2.util.Misc;
import ucar.unidata.geoloc.LatLonPoint;
import ucar.unidata.geoloc.LatLonRect;
import ucar.unidata.util.test.Assert2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/**
 * Test Grib Collection reading.
 * LOOK: Tests are flakey, is there a caching issue?
 *
 * @author caron
 * @since 2/9/2016.
 */
@NeedsCdmUnitTest
public class TestGribCoverageRead {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  CalendarDate useDate = CalendarDate.parseISOformat(null, "2014-10-27T06:00:00Z");

  @Test
  public void TestTwoDRead() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_conus80/gfsConus80_file.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(2, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertEquals(FeatureType.FMRC, gds.getCoverageType());

      String covName = "Temperature_isobaric";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(6 * 36 * 29 * 65 * 93 * 4, size);

      // LOOK if we dont set the runtime, assume latest. driven by Cdmrf spec. could be different.
      SubsetParams subset = new SubsetParams().setVertCoord(300.0).setTime(useDate);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 1, 65, 93}, data.getShape());

      float first = data.getFloat(0);
      float last = data.getFloat((int) data.getSize() - 1);
      logger.debug("data first = {} last = {}", first, last);
      assertThat(Misc.nearlyEquals(241.699997, first));
      assertThat(Misc.nearlyEquals(225.099991, last));
    }
  }

  @Test
  public void TestBestRead() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_conus80/gfsConus80_file.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(2, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(1);
      Assertions.assertEquals(FeatureType.GRID, gds.getCoverageType());

      String covName = "Temperature_isobaric";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(41 * 29 * 65 * 93 * 4, size);

      SubsetParams subset = new SubsetParams().setVertCoord(300.0).setTime(useDate);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 65, 93}, data.getShape());

      float first = data.getFloat(0);
      float last = data.getFloat((int) data.getSize() - 1);
      logger.debug("data first = {} last = {}", first, last);
      assertThat(Misc.nearlyEquals(241.699997, first));
      assertThat(Misc.nearlyEquals(225.099991, last));
    }
  }

  @Test
  public void TestSRCRead() throws IOException, InvalidRangeException {
    String endpoint =
        TestDir.cdmUnitTestDir + "gribCollections/gfs_conus80/20141025/GFS_CONUS_80km_20141025_0000.grib1.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertEquals(FeatureType.GRID, gds.getCoverageType());

      String covName = "Temperature_isobaric";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(25243920, size);

      SubsetParams subset = new SubsetParams().setVertCoord(200.0).setTimeOffset(42.0);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 65, 93}, data.getShape());

      float first = data.getFloat(0);
      float last = data.getFloat((int) data.getSize() - 1);
      logger.debug("data first = {} last = {}", first, last);
      Assert2.assertNearlyEquals(219.5f, first);
      Assert2.assertNearlyEquals(218.6f, last);
    }
  }

  @Test
  public void TestMRUTCRead() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/anal/HRRRanalysis.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertEquals(FeatureType.GRID, gds.getCoverageType());

      String covName = "Temperature_isobaric";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(4 * 5 * 1377 * 2145 * 4, size);

      SubsetParams subset = new SubsetParams().setVertCoord(70000).setTimeOffset(2);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 1377, 2145}, data.getShape());

      float val = data.getFloat(40600);
      logger.debug("data val at {} = {}", 40600, val);
      assertThat(Misc.nearlyEquals(281.627563, val));

      val = data.getFloat(55583);
      logger.debug("data val at {} = {}", 55583, val);
      assertThat(Misc.nearlyEquals(281.690063, val));
    }
  }

  @Test
  public void TestMRUTPRead() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/tp/GFSonedega.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertEquals(FeatureType.GRID, gds.getCoverageType());

      String covName = "Relative_humidity_sigma";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(2 * 181 * 360 * 4, size);

      SubsetParams subset = new SubsetParams().setTimeOffset(6);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 181, 360}, data.getShape());

      float val = data.getFloat(3179);
      logger.debug("data val at {} = {}", 3179, val);
      Assert2.assertNearlyEquals(98.0, val);

      val = data.getFloat(5020);
      logger.debug("data val at {} = {}", 5020, val);
      Assert2.assertNearlyEquals(60.0, val);
    }
  }

  @Test
  public void TestPofPRead() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_conus80/gfsConus80_file.ncx4";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(2, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertEquals(FeatureType.FMRC, gds.getCoverageType());

      String covName = "Vertical_velocity_pressure_isobaric";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      long size = cover.getSizeInBytes();
      Assertions.assertEquals(6 * 35 * 9 * 65 * 93 * 4, size);

      SubsetParams subset = new SubsetParams().setRunTime(CalendarDate.parseISOformat(null, "2014-10-24T12:00:00Z"))
          .setTimeOffset(42).setVertCoord(500);
      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(new int[] {1, 1, 1, 65, 93}, data.getShape());

      float val = data.getFloat(0);
      logger.debug("data val first = {}", val);
      Assert2.assertNearlyEquals(-0.10470009f, val);

      val = data.getFloat((int) data.getSize() - 1);
      logger.debug("data val last = {}", val);
      Assert2.assertNearlyEquals(0.18079996f, val);
    }
  }

  @Test
  public void shouldNotReturnNaNsWhenReadingMRMSData() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/mrms/MRMS_CONUS_BaseReflectivity_20230914_1750.grib2";

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.getCoverageCollections().get(0);

      String coverageName = "MergedReflectivityComposite_altitude_above_msl";
      Coverage coverage = coverageCollection.findCoverage(coverageName);

      CalendarDate start = CalendarDate.parseISOformat(null, "2023-09-14T17:50:16Z");
      CalendarDate end = CalendarDate.parseISOformat(null, "2023-09-14T17:58:42Z");
      CalendarDateRange dateRange = CalendarDateRange.of(start, end);
      LatLonRect latLonRect = new LatLonRect(LatLonPoint.create(30, -90), LatLonPoint.create(30.01, -89.99));
      SubsetParams subset = new SubsetParams().setTimeRange(dateRange).setLatLonBoundingBox(latLonRect);

      GeoReferencedArray geo = coverage.readData(subset);
      Array data = geo.getData();
      IndexIterator iterator = data.getIndexIterator();
      while (iterator.hasNext()) {
        assertThat(iterator.getFloatNext()).isNotNaN();
      }
    }
  }
}
