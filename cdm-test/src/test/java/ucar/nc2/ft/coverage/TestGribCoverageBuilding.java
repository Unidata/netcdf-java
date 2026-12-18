/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.coverage;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.Attribute;
import ucar.nc2.constants.AxisType;
import ucar.nc2.constants.CDM;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.time.CalendarDate;
import ucar.unidata.geoloc.projection.LatLonProjection;
import ucar.unidata.util.test.Assert2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;

/**
 * Description
 *
 * @author John
 * @since 8/17/2015
 */
@NeedsCdmUnitTest
public class TestGribCoverageBuilding {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void testScalarRuntimeCoordinate() throws IOException {

    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1.ncx4";
    String gridName = "Pressure_surface";

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection cd = cc.getCoverageCollections().get(0);
      Coverage cov = cd.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);
      CoverageCoordSys csys = cov.getCoordSys();
      Assertions.assertNotNull(csys, "CoverageCoordSys");

      CoverageCoordAxis1D runtime = (CoverageCoordAxis1D) csys.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtime, AxisType.RunTime.toString());
      Assertions.assertTrue(runtime instanceof CoverageCoordAxis1D, runtime.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.regularPoint, runtime.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.scalar, runtime.getDependenceType());
      CalendarDate startDate = runtime.makeDate(runtime.getCoordMidpoint(0));
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), startDate);
    }
  }

  @Test
  public void test2DTimeCoordinates() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km.ncx4";
    String gridName = "Pressure_surface";

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      Assertions.assertEquals(2, cc.getCoverageCollections().size());
      CoverageCollection cd = cc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(cd, FeatureType.FMRC.toString());

      Coverage cov = cd.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);
      CoverageCoordSys csys = cov.getCoordSys();
      Assertions.assertNotNull(csys, "CoverageCoordSys");

      CoverageCoordAxis runtime = csys.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtime, AxisType.RunTime.toString());
      Assertions.assertTrue(runtime instanceof CoverageCoordAxis1D, runtime.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, runtime.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.independent, runtime.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), runtime.makeDate(0));
      Assert2.assertNearlyEquals(6.0, runtime.getResolution());

      CoverageCoordAxis time = csys.getAxis(AxisType.TimeOffset);
      Assertions.assertNotNull(time, AxisType.TimeOffset.toString());
      Assertions.assertTrue(time instanceof TimeOffsetAxis, time.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, time.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.independent, time.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), time.makeDate(0));
      Assert2.assertNearlyEquals(6.0, time.getResolution());
      Assertions.assertEquals(true, csys.isTime2D(time));
    }
  }

  @Test
  public void testBestTimeCoordinates() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km.ncx4";
    String gridName = "Pressure_surface";

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      Assertions.assertEquals(2, cc.getCoverageCollections().size());
      CoverageCollection cd = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(cd, FeatureType.GRID.toString());

      Coverage cov = cd.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);
      CoverageCoordSys csys = cov.getCoordSys();
      Assertions.assertNotNull(csys, "CoverageCoordSys");

      CoverageCoordAxis time = csys.getAxis(AxisType.Time);
      Assertions.assertNotNull(time, AxisType.Time.toString());
      Assertions.assertTrue(time instanceof CoverageCoordAxis1D, time.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, time.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.independent, time.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), time.makeDate(0));
      Assert2.assertNearlyEquals(6.0, time.getResolution());
      Assertions.assertEquals(false, csys.isTime2D(time));

      CoverageCoordAxis runtime = csys.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtime, AxisType.RunTime.toString());
      Assertions.assertTrue(runtime instanceof CoverageCoordAxis1D, runtime.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, runtime.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.dependent, runtime.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), runtime.makeDate(0));
    }
  }

  @Test
  public void testTimeOffsetSubsetWhenTimePresent() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1";
    String gridName = "Temperature_isobaric";
    logger.debug("file {} coverage {}", filename, gridName);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      CoverageCollection cd = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(cd, FeatureType.GRID.toString());

      Coverage cov = cd.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);

      CoverageCoordSys csys = cov.getCoordSys();
      Assertions.assertNotNull(csys, "CoverageCoordSys");

      CoverageCoordAxis time = csys.getAxis(AxisType.Time);
      Assertions.assertNotNull(time, AxisType.Time.toString());
      Assertions.assertTrue(time instanceof CoverageCoordAxis1D, time.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, time.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.independent, time.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), time.makeDate(0));
      Assert2.assertNearlyEquals(6.0, time.getResolution());

      CoverageCoordAxis runtime = csys.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(runtime, AxisType.RunTime.toString());
      Assertions.assertTrue(runtime instanceof CoverageCoordAxis1D, runtime.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.regularPoint, runtime.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.scalar, runtime.getDependenceType());
      Assertions.assertEquals(CalendarDate.parseISOformat(null, "2012-02-27T00:00:00Z"), runtime.makeDate(0));
    }
  }

  @Test
  public void testGaussianLats() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "formats/grib1/cfs.wmo";
    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(cc, filename);
      String gridName = "Albedo_surface_Average";

      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection cd = cc.getCoverageCollections().get(0);
      Coverage cov = cd.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);
      CoverageCoordSys csys = cov.getCoordSys();
      Assertions.assertNotNull(csys, "CoverageCoordSys");

      CoverageCoordAxis latAxis = csys.getAxis(AxisType.Lat);
      Assertions.assertNotNull(latAxis, AxisType.RunTime.toString());
      Assertions.assertTrue(latAxis instanceof CoverageCoordAxis1D, latAxis.getClass().getName());
      Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, latAxis.getSpacing());
      Assertions.assertEquals(CoverageCoordAxis.DependenceType.independent, latAxis.getDependenceType());

      Attribute att = latAxis.findAttribute(CDM.GAUSSIAN);
      Assertions.assertNotNull(att);
      Assertions.assertEquals("true", att.getStringValue());
    }
  }

  // This test demonstrated the bug in https://github.com/Unidata/thredds/issues/1048.
  @Test
  public void testLatLonCoordTransformAddedToCollection() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/GFS_Global_2p5deg_20150301_0000.grib2.ncx4";
    try (FeatureDatasetCoverage featDsetCov = CoverageDatasetFactory.open(filename)) {
      Assertions.assertEquals(1, featDsetCov.getCoverageCollections().size());
      CoverageCollection covColl = featDsetCov.getCoverageCollections().get(0);

      Assertions.assertEquals(1, covColl.getCoordTransforms().size());
      CoverageTransform covTransform = covColl.getCoordTransforms().get(0);
      Assertions.assertTrue(covTransform.getProjection() instanceof LatLonProjection);

      Attribute gridMappingNameAttrib = covTransform.findAttribute("grid_mapping_name");
      Assertions.assertNotNull(gridMappingNameAttrib, "CoverageTransform didn't contain 'grid_mapping_name' attribute.");
      Assertions.assertEquals("latitude_longitude", gridMappingNameAttrib.getStringValue());
    }
  }
}
