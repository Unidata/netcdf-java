/*
 * Copyright (c) 2015-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.coverage;

import static com.google.common.truth.Truth.assertThat;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.Index;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.Range;
import ucar.nc2.constants.AxisType;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.Coverage;
import ucar.nc2.ft2.coverage.CoverageCollection;
import ucar.nc2.ft2.coverage.CoverageCoordAxis;
import ucar.nc2.ft2.coverage.CoverageCoordAxis.Spacing;
import ucar.nc2.ft2.coverage.CoverageCoordAxis1D;
import ucar.nc2.ft2.coverage.CoverageCoordSys;
import ucar.nc2.ft2.coverage.CoverageDatasetFactory;
import ucar.nc2.ft2.coverage.FeatureDatasetCoverage;
import ucar.nc2.ft2.coverage.GeoReferencedArray;
import ucar.nc2.ft2.coverage.SubsetParams;
import ucar.nc2.ft2.coverage.TimeOffsetAxis;
import ucar.nc2.grib.collection.GribDataReader;
import ucar.nc2.time.CalendarDate;
import ucar.nc2.time.CalendarDateRange;
import ucar.unidata.util.test.Assert2;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

/**
 * Test CoverageSubsetTime, esp 2DTime
 */
@NeedsCdmUnitTest
public class TestCoverageSubsetTime {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @BeforeAll
  public static void before() {
    GribDataReader.validator = new GribCoverageValidator();
  }

  @AfterAll
  public static void after() {
    GribDataReader.validator = null;
  }

  @Test // there is no interval with offset value = 51
  public void testNoIntervalFound() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("test1Runtime1TimeOffset Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T12:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      double offsetVal = 51.0; // should fail
      params.set(SubsetParams.timeOffset, offsetVal);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      testGeoArray(geo, runtime, null, offsetVal);

      // should be empty, but instead its a bunch of NaNs
      assert Float.isNaN(geo.getData().getFloat(0));
    }
  }

  @Test // 1 runtime, 1 timeOffset (Time2DCoordSys case 1a)
  public void test1Runtime1TimeOffset() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("test1Runtime1TimeOffset Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T06:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      double offsetVal = 205.0;
      params.set(SubsetParams.timeOffset, offsetVal);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      testGeoArray(geo, runtime, null, offsetVal);

      // LOOK need to test data
    }
  }


  // Momentum_flux_u-component_surface_Mixed_intervals_Average runtime=2015-03-01T00:00:00Z (0) ens=0.000000 (-1)
  // time=2015-03-06T19:30:00Z (46) vert=0.000000 (-1)
  @Test // 1 runtime, 1 time (Time2DCoordSys case 1b)
  public void test1Runtime1TimeIntervalEdge() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("test1Runtime1TimeInterval Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T00:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      CalendarDate time = CalendarDate.parseISOformat(null, "2015-03-06T19:30:00Z"); // (6,12), (12,18)
      params.set(SubsetParams.time, time);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      testGeoArray(geo, runtime, time, null);

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 3, 0));
      Assert2.assertNearlyEquals(0.244f, testValue);
    }
  }


  // Momentum_flux_u-component_surface_Mixed_intervals_Average runtime=2015-03-01T06:00:00Z (1) ens=0.000000 (-1)
  // time=2015-03-01T12:00:00Z (1) vert=0.000000 (-1)
  @Test // 1 runtime, 1 time (Time2DCoordSys case 1b)
  public void test1Runtime1TimeInterval() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("test1Runtime1TimeInterval Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T06:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      CalendarDate time = CalendarDate.parseISOformat(null, "2015-03-01T11:00:00Z"); // (6,12), (12,18)
      params.set(SubsetParams.time, time);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      testGeoArray(geo, runtime, time, null);

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 2, 2));
      Assert2.assertNearlyEquals(0.073f, testValue);
    }
  }

  // Slice Total_ozone_entire_atmosphere_single_layer runtime=2015-03-01T06:00:00Z (1) ens=0.000000 (-1)
  // time=2015-03-01T12:00:00Z (2) vert=0.000000 (-1)
  @Test // 1 runtime, 1 time (Time2DCoordSys case 1b)
  public void test1Runtime1Time() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Total_ozone_entire_atmosphere_single_layer";

    logger.debug("test1Runtime1Time Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T06:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      CalendarDate time = CalendarDate.parseISOformat(null, "2015-03-01T12:00:00Z");
      params.set(SubsetParams.time, time);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      testGeoArray(geo, runtime, time, null);

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 1, 0));
      Assert2.assertNearlyEquals(371.5, testValue);
    }
  }

  @Test // 1 runtime, all times (Time2DCoordSys case 1c)
  public void testConstantRuntime() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("testConstantRuntime Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate runtime = CalendarDate.parseISOformat(null, "2015-03-01T12:00:00Z");
      params.set(SubsetParams.runtime, runtime);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      CoverageCoordSys geoCs = geo.getCoordSysForData();

      CoverageCoordAxis runtimeAxis = geoCs.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtimeAxis);
      Assertions.assertTrue(runtimeAxis instanceof CoverageCoordAxis1D);
      Assertions.assertEquals(1, runtimeAxis.getNcoords());
      CoverageCoordAxis1D runtimeAxis1D = (CoverageCoordAxis1D) runtimeAxis;
      Assertions.assertEquals(runtime, runtimeAxis.makeDate(runtimeAxis1D.getCoordMidpoint(0)), "runtime coord");

      CoverageCoordAxis1D timeAxis = (CoverageCoordAxis1D) geoCs.getAxis(AxisType.TimeOffset);
      Assertions.assertNotNull(timeAxis);
      Assertions.assertEquals(92, timeAxis.getNcoords());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.discontiguousInterval, timeAxis.getSpacing());
      Assert2.assertNearlyEquals(0.0, timeAxis.getStartValue());
      Assert2.assertNearlyEquals(384.0, timeAxis.getEndValue());

      // LOOK need to test data
    }
  }

  @Test // all runtimes, 1 timeOffset (Time2DCoordSys case 2a)
  public void testConstantOffset() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Momentum_flux_u-component_surface_Mixed_intervals_Average";

    logger.debug("testConstantOffset Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      double offsetVal = 205.0;
      params.set(SubsetParams.timeOffset, offsetVal);
      params.set(SubsetParams.runtimeAll, true);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      CoverageCoordSys geoCs = geo.getCoordSysForData();

      CoverageCoordAxis1D runtimeAxis = (CoverageCoordAxis1D) geoCs.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtimeAxis);
      Assertions.assertEquals(4, runtimeAxis.getNcoords());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.regularPoint, runtimeAxis.getSpacing());
      Assert2.assertNearlyEquals(0.0, runtimeAxis.getCoordMidpoint(0));
      Assert2.assertNearlyEquals(6.0, runtimeAxis.getResolution());

      CoverageCoordAxis timeAxis = geoCs.getAxis(AxisType.TimeOffset);
      Assertions.assertNotNull(timeAxis);
      Assertions.assertTrue(timeAxis instanceof CoverageCoordAxis1D);
      Assertions.assertEquals(1, timeAxis.getNcoords());
      CoverageCoordAxis1D timeAxis1D = (CoverageCoordAxis1D) timeAxis;
      if (timeAxis.isInterval()) {
        Assertions.assertTrue(timeAxis1D.getCoordEdge1(0) <= offsetVal, "time coord lower"); // lower <= time
        Assertions.assertTrue(timeAxis1D.getCoordEdge2(0) >= offsetVal, "time coord lower"); // upper >= time

      } else {
        Assert2.assertNearlyEquals(offsetVal, timeAxis1D.getCoordMidpoint(0));
      }

      // LOOK need to test data
    }
  }

  @Test // all runtimes, 1 time (Time2DCoordSys case 2a) not time interval
  public void testConstantForecast() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Pressure_convective_cloud_bottom";

    logger.debug("testConstantForecast Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      CalendarDate time = CalendarDate.parseISOformat(null, "2015-03-01T15:00:00Z");
      params.set(SubsetParams.time, time);
      params.set(SubsetParams.runtimeAll, true);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);
      CoverageCoordSys geoCs = geo.getCoordSysForData();

      CoverageCoordAxis1D runtimeAxis = (CoverageCoordAxis1D) geoCs.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtimeAxis);
      Assertions.assertEquals(3, runtimeAxis.getNcoords());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, runtimeAxis.getSpacing());
      Assert2.assertNearlyEquals(0.0, runtimeAxis.getCoordMidpoint(0));
      Assert2.assertNearlyEquals(6.0, runtimeAxis.getResolution());

      CoverageCoordAxis timeAxis = geoCs.getAxis(AxisType.Time);
      if (timeAxis != null) {
        Assertions.assertTrue(timeAxis instanceof CoverageCoordAxis1D);
        Assertions.assertEquals(1, timeAxis.getNcoords());
        CoverageCoordAxis1D timeAxis1D = (CoverageCoordAxis1D) timeAxis;
        if (timeAxis.isInterval()) {
          CalendarDate lower = timeAxis1D.makeDate(timeAxis1D.getCoordEdge1(0));
          Assertions.assertTrue(!lower.isAfter(time), "time coord lower"); // lower <= time
          CalendarDate upper = timeAxis1D.makeDate(timeAxis1D.getCoordEdge2(0));
          Assertions.assertTrue(!upper.isBefore(time), "time coord lower"); // upper >= time

        } else {
          Assertions.assertEquals(time, timeAxis1D.makeDate(timeAxis1D.getCoordMidpoint(0)), "time coord");
        }
      }

      CoverageCoordAxis timeOffsetAxis = geoCs.getAxis(AxisType.TimeOffset);
      if (timeOffsetAxis != null) {
        Assertions.assertTrue(timeOffsetAxis instanceof TimeOffsetAxis);
        Assertions.assertEquals(3, timeOffsetAxis.getNcoords());
        Assertions.assertEquals(CoverageCoordAxis.DependenceType.dependent, timeOffsetAxis.getDependenceType());
        Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, timeOffsetAxis.getSpacing()); // LOOK wrong
      }
    }
  }

  public static void testGeoArray(GeoReferencedArray geo, CalendarDate runtime, CalendarDate time, Double offsetVal) {
    CoverageCoordSys geoCs = geo.getCoordSysForData();

    CoverageCoordAxis runtimeAxis = geoCs.getAxis(AxisType.RunTime);
    Assertions.assertNotNull(runtimeAxis);
    Assertions.assertTrue(runtimeAxis instanceof CoverageCoordAxis1D);
    Assertions.assertEquals(1, runtimeAxis.getNcoords());
    CoverageCoordAxis1D runtimeAxis1D = (CoverageCoordAxis1D) runtimeAxis;
    if (runtime != null)
      Assertions.assertEquals(runtime, runtimeAxis.makeDate(runtimeAxis1D.getCoordMidpoint(0)), "runtime coord");

    CoverageCoordAxis timeAxis = geoCs.getAxis(AxisType.TimeOffset);
    if (timeAxis == null)
      timeAxis = geoCs.getAxis(AxisType.Time);

    Assertions.assertNotNull(timeAxis);
    Assertions.assertTrue(timeAxis instanceof CoverageCoordAxis1D);
    Assertions.assertEquals(1, timeAxis.getNcoords());
    CoverageCoordAxis1D timeAxis1D = (CoverageCoordAxis1D) timeAxis;
    if (offsetVal != null)
      time = timeAxis1D.makeDate(offsetVal);

    if (time != null) {
      if (timeAxis.isInterval()) {
        CalendarDate lower = timeAxis1D.makeDate(timeAxis1D.getCoordEdge1(0));
        Assertions.assertTrue(!lower.isAfter(time), "time coord lower"); // lower <= time
        CalendarDate upper = timeAxis1D.makeDate(timeAxis1D.getCoordEdge2(0));
        Assertions.assertTrue(!upper.isBefore(time), "time coord lower"); // upper >= time
      } else {
        Assertions.assertEquals(time, timeAxis1D.makeDate(timeAxis1D.getCoordMidpoint(0)), "time coord");
      }
    }

    int[] shapeCs = geoCs.getShape();
    int[] dataShape = geo.getData().getShape();

    Assertions.assertArrayEquals(shapeCs, dataShape, "geo shape");
  }


  ////////////////////////////////////////////////////////////////////////////////////////////
  // Best

  @Test
  public void testBestPresent() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Temperature_altitude_above_msl";

    logger.debug("testBestPresent Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      params.set(SubsetParams.timePresent, true);
      params.setVertCoord(3658.0);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);

      // should not be missing !
      assert !Float.isNaN(geo.getData().getFloat(0));

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 3, 0));
      Assert2.assertNearlyEquals(244.8f, testValue);
    }
  }

  @Test
  public void testBestTimeCoord() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Temperature_altitude_above_msl";

    logger.debug("testBestPresent Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      params.setTime(CalendarDate.parseISOformat(null, "2015-03-03T00:00:00Z"));
      params.setVertCoord(3658.0);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);

      // should not be missing !
      assert !Float.isNaN(geo.getData().getFloat(0));

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 0, 0));
      Assert2.assertNearlyEquals(244.3f, testValue);
    }
  }

  @Test
  public void testBestTimeOffsetCoord() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Temperature_altitude_above_msl";

    logger.debug("testBestPresent Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      params.setTimeOffset(48.0);
      params.setVertCoord(3658.0);
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = cover.readData(params);

      // should not be missing !
      assert !Float.isNaN(geo.getData().getFloat(0));

      Array data = geo.getData();
      Index ai = data.getIndex();
      float testValue = data.getFloat(ai.set(0, 0, 3, 0));
      Assert2.assertNearlyEquals(250.5, testValue);
    }
  }

  ///////////////////////////////////////////////////////////////////////////////////////////
  // SRC

  @Test
  public void testSrcNoParams() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1";
    String covName = "Temperature_isobaric";

    logger.debug("testSrcNoParams Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      SubsetParams params = new SubsetParams();
      logger.debug("  subset {}", params);
      GeoReferencedArray geo = cover.readData(params);

      int[] resultShape = geo.getData().getShape();
      int[] expectShape = new int[] {36, 29, 65, 93};
      Assertions.assertArrayEquals(expectShape, resultShape, "shape");
    }
  }

  @Test
  public void testSrcTimePresent() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1";
    String covName = "Temperature_isobaric";

    logger.debug("testSrcTimePresent Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      CoverageCoordSys cs = cover.getCoordSys();
      CoverageCoordAxis timeAxis = cs.getAxis(AxisType.Time);
      Assertions.assertNotNull(timeAxis, "timeoffset axis");
      Assertions.assertEquals(36, timeAxis.getNcoords());

      SubsetParams params = new SubsetParams();
      params.set(SubsetParams.timePresent, true);
      logger.debug("  subset {}", params);
      GeoReferencedArray geo = cover.readData(params);

      int[] resultShape = geo.getData().getShape();
      int[] expectShape = new int[] {1, 29, 65, 93};
      Assertions.assertArrayEquals(expectShape, resultShape, "shape");

      CoverageCoordSys geocs = geo.getCoordSysForData();
      CoverageCoordAxis toAxis2 = geocs.getAxis(AxisType.Time);
      Assertions.assertNotNull(toAxis2, "timeoffset axis");
      Assertions.assertEquals(1, toAxis2.getNcoords());
    }
  }

  @Test
  public void testDiscontiguousIntervalSubsetSingleTime() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/GFS_Global_2p5deg_20150301_0000.grib2.ncx4";
    String covName = "Total_precipitation_surface_Mixed_intervals_Accumulation";

    logger.debug("testDiscontiguousIntervalSubsetSingleTime Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();
      SubsetParams params = new SubsetParams();

      CalendarDate runTime = CalendarDate.parseISOformat(null, "2015-03-01T00:00:00Z");
      params.setRunTime(runTime);
      CalendarDate validTime = CalendarDate.parseISOformat(null, "2015-03-02T06:00:00Z");
      params.setTime(validTime);
      logger.debug("  subset {}", params);
      // expect: any interval [start, stop] containing the requested time
      // idx interval
      // 08 (24.000000, 27.000000) == (2015-03-02T00:00:00Z, 2015-03-02T03:00:00Z)
      // 09 (24.000000, 30.000000) == (2015-03-02T00:00:00Z, 2015-03-02T06:00:00Z)
      // 10 (30.000000, 33.000000) == (2015-03-02T06:00:00Z, 2015-03-02T09:00:00Z)
      // 11 (30.000000, 36.000000) == (2015-03-02T06:00:00Z, 2015-03-02T12:00:00Z)
      // 12 (36.000000, 39.000000) == (2015-03-02T12:00:00Z, 2015-03-02T15:00:00Z)
      int expectedStartIndex = 9;
      int expectedEndIndex = 11;

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      CoverageCoordAxis timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));

      // multiple matches
      params = new SubsetParams();
      params.setRunTime(runTime);
      validTime = CalendarDate.parseISOformat(null, "2015-03-02T7:00:00Z");
      params.setTime(validTime);
      expectedStartIndex = 10;
      expectedEndIndex = 11;

      geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));
    }
  }

  @Test
  public void testDiscontiguousIntervalSubsetSpecificOffsets() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/GFS_Global_2p5deg_20150301_0000.grib2.ncx4";
    String covName = "Total_precipitation_surface_Mixed_intervals_Accumulation";

    logger.debug("testDiscontiguousIntervalSubsetSpecificOffsets Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();
      SubsetParams params = new SubsetParams();

      CalendarDate runTime = CalendarDate.parseISOformat(null, "2015-03-01T00:00:00Z");
      params.setRunTime(runTime);
      double intervalStart = 30;
      double intervalStop = 33;
      params.setTimeOffsetIntv(new double[] {intervalStart, intervalStop});
      logger.debug("  subset {}", params);
      // expect: any interval [(]start, stop] containing the requested time
      // idx interval
      // 08 (24.000000, 27.000000) == (2015-03-02T00:00:00Z, 2015-03-02T03:00:00Z)
      // 09 (24.000000, 30.000000) == (2015-03-02T00:00:00Z, 2015-03-02T06:00:00Z)
      // 10 (30.000000, 33.000000) == (2015-03-02T06:00:00Z, 2015-03-02T09:00:00Z)
      // 11 (30.000000, 36.000000) == (2015-03-02T06:00:00Z, 2015-03-02T12:00:00Z)
      // 12 (36.000000, 39.000000) == (2015-03-02T12:00:00Z, 2015-03-02T15:00:00Z)
      int expectedStartIndex = 10; // only one match :-)
      int expectedEndIndex = expectedStartIndex;

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      CoverageCoordAxis timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));

      params = new SubsetParams();
      params.setRunTime(runTime);
      intervalStart = 30;
      intervalStop = 36;
      params.setTimeOffsetIntv(new double[] {intervalStart, intervalStop});
      logger.debug("  subset {}", params);
      // expect: any interval [(]start, stop] containing the requested time
      // idx interval
      // 08 (24.000000, 27.000000) == (2015-03-02T00:00:00Z, 2015-03-02T03:00:00Z)
      // 09 (24.000000, 30.000000) == (2015-03-02T00:00:00Z, 2015-03-02T06:00:00Z)
      // 10 (30.000000, 33.000000) == (2015-03-02T06:00:00Z, 2015-03-02T09:00:00Z)
      // 11 (30.000000, 36.000000) == (2015-03-02T06:00:00Z, 2015-03-02T12:00:00Z)
      // 12 (36.000000, 39.000000) == (2015-03-02T12:00:00Z, 2015-03-02T15:00:00Z)
      expectedStartIndex = 11; // only one match :-)
      expectedEndIndex = expectedStartIndex;

      geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));

    }
  }

  @Test
  public void testDiscontiguousIntervalSubsetSpecificOffsetsNoExactMatch() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/GFS_Global_2p5deg_20150301_0000.grib2.ncx4";
    String covName = "Total_precipitation_surface_Mixed_intervals_Accumulation";

    logger.debug("testDiscontiguousIntervalSubsetSpecificOffsetsNoExactMatch Dataset {} coverage {}", endpoint,
        covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();
      SubsetParams params = new SubsetParams();

      CalendarDate runTime = CalendarDate.parseISOformat(null, "2015-03-01T00:00:00Z");
      params.setRunTime(runTime);
      double intervalStart = 30;
      double intervalStop = 39;
      params.setTimeOffsetIntv(new double[] {intervalStart, intervalStop});
      logger.debug("  subset {}", params);
      // expect: any interval [(]start, stop] containing the requested time
      // idx interval
      // 08 (24.000000, 27.000000) == (2015-03-02T00:00:00Z, 2015-03-02T03:00:00Z)
      // 09 (24.000000, 30.000000) == (2015-03-02T00:00:00Z, 2015-03-02T06:00:00Z)
      // 10 (30.000000, 33.000000) == (2015-03-02T06:00:00Z, 2015-03-02T09:00:00Z)
      // 11 (30.000000, 36.000000) == (2015-03-02T06:00:00Z, 2015-03-02T12:00:00Z)
      // 12 (36.000000, 39.000000) == (2015-03-02T12:00:00Z, 2015-03-02T15:00:00Z)
      // no exact match on interval, so for now match closest midpoint with smallest width
      // midpoint is 34.9
      // 10 has midpoint of 31.5
      // 11 has midpoint of 33
      // 12 has midpoint of 37.5
      // so index 11 is closest
      int expectedStartIndex = 11;
      int expectedEndIndex = expectedStartIndex;

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      CoverageCoordAxis timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));
    }
  }

  @Test
  public void testDiscontiguousIntervalSubsetTimeRange() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/GFS_Global_2p5deg_20150301_0000.grib2.ncx4";
    String covName = "Total_precipitation_surface_Mixed_intervals_Accumulation";

    logger.debug("testDiscontiguousIntervalTime Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();
      SubsetParams params = new SubsetParams();

      CalendarDate runTime = CalendarDate.parseISOformat(null, "2015-03-01T00:00:00Z");
      params.setRunTime(runTime);

      CalendarDate subsetTimeStart = CalendarDate.parseISOformat(null, "2015-03-02T06:00:00Z");
      CalendarDate subsetTimeEnd = CalendarDate.parseISOformat(null, "2015-03-02T12:00:00Z");
      // expect: any interval containing or ending on the start or end times
      // idx keep interval
      // 08 N (24.000000, 27.000000) == (2015-03-02T00:00:00Z, 2015-03-02T03:00:00Z)
      // 09 Y (24.000000, 30.000000) == (2015-03-02T00:00:00Z, 2015-03-02T06:00:00Z)
      // 10 Y (30.000000, 33.000000) == (2015-03-02T06:00:00Z, 2015-03-02T09:00:00Z)
      // 11 Y (30.000000, 36.000000) == (2015-03-02T06:00:00Z, 2015-03-02T12:00:00Z)
      // 12 N (36.000000, 39.000000) == (2015-03-02T12:00:00Z, 2015-03-02T15:00:00Z)
      int expectedStartIndex = 9;
      int expectedEndIndex = 11;
      params.setTimeRange(CalendarDateRange.of(subsetTimeStart, subsetTimeEnd));
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      CoverageCoordAxis timeAxis = geo.findCoordAxis("time");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));
    }
  }

  @Test
  public void testRegularIntervalSubsetTimeRange() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "tds/ncep/NAM_CONUS_12km_20100915_1200.grib2";
    String covName = "Total_precipitation_surface_3_Hour_Accumulation";

    logger.debug("testRegularIntervalSubsetTimeRange Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();
      SubsetParams params = new SubsetParams();

      CalendarDate subsetTimeStart = CalendarDate.parseISOformat(null, "2010-09-15T16:00:00Z");
      CalendarDate subsetTimeEnd = CalendarDate.parseISOformat(null, "2010-09-15T23:00:00Z");
      // expect times are regular offsets 3, 6, 9, ... from reftime 2010-09-15T12:00:00Z
      int expectedStartIndex = 1;
      int expectedEndIndex = 3;
      params.setTimeRange(CalendarDateRange.of(subsetTimeStart, subsetTimeEnd));
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      assertThat(geo.getData().getSize()).isGreaterThan(0);
      assertThat(geo.getData().getDouble(0)).isEqualTo(1.0);
      assertThat(geo.getData().getDouble(1)).isEqualTo(0.0);

      CoverageCoordAxis timeAxis = geo.findCoordAxis("time1");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.regularInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));
    }
  }

  @Test
  public void testDiscontiguousIntervalSubsetTimeRangeStartNoInInterval() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "datasets/NDFD-CONUS-5km/NDFD-CONUS-5km.ncx4";
    String covName = "Minimum_temperature_height_above_ground_12_Hour_Minimum";

    logger.debug("testDiscontiguousIntervalTime Dataset {} coverage {}", endpoint, covName);

    try (FeatureDatasetCoverage featureDatasetCoverage = CoverageDatasetFactory.open(endpoint)) {
      assertThat(featureDatasetCoverage).isNotNull();
      CoverageCollection coverageCollection = featureDatasetCoverage.findCoverageDataset(FeatureType.GRID);
      assertThat(coverageCollection).isNotNull();
      Coverage coverage = coverageCollection.findCoverage(covName);
      assertThat(coverage).isNotNull();

      SubsetParams params = new SubsetParams();

      // key point of test - start time lands between two discontiguous time windows
      CalendarDate subsetTimeStart = CalendarDate.parseISOformat(null, "2013-12-18T20:00:00Z");
      CalendarDate subsetTimeEnd = CalendarDate.parseISOformat(null, "2013-12-19T13:00:00Z");
      // expect: any interval containing or ending on the start or end times
      // idx keep interval
      // 0 N ( 84.000000, 96.000000) == (2013-12-15T12:00:00Z, 2013-12-16T00:00:00Z)
      // 1 N (108.000000, 120.000000) == (2013-12-16T12:00:00Z, 2013-12-17T00:00:00Z)
      // 2 N (132.000000, 144.000000) == (2013-12-17T12:00:00Z, 2013-12-18T00:00:00Z)
      // 3 Y (156.000000, 168.000000) == (2013-12-18T12:00:00Z, 2013-12-19T00:00:00Z)
      // 4 Y (180.000000, 192.000000) == (2013-12-19T12:00:00Z, 2013-12-20T00:00:00Z)
      // 5 N (204.000000, 216.000000) == (2013-12-20T12:00:00Z, 2013-12-21T00:00:00Z)
      int expectedStartIndex = 3;
      int expectedEndIndex = 4;
      params.setTimeRange(CalendarDateRange.of(subsetTimeStart, subsetTimeEnd));
      logger.debug("  subset {}", params);

      GeoReferencedArray geo = coverage.readData(params);
      assertThat(geo).isNotNull();
      CoverageCoordAxis timeAxis = geo.findCoordAxis("time1");
      assertThat(timeAxis).isNotNull();
      assertThat(timeAxis.getSpacing()).isEqualTo(Spacing.discontiguousInterval);
      assertThat(timeAxis.getRange()).isEqualTo(new Range(expectedStartIndex, expectedEndIndex));
    }
  }
  ///////////////////////////////////////////////////////////////////////////////////////////
  // ENsemble

  // result.add(new Object[]{TestDir.cdmUnitTestDir + "ft/coverage/MM_cnrm_129_red.ncml", FeatureType.FMRC,
  // "geopotential"});


}
