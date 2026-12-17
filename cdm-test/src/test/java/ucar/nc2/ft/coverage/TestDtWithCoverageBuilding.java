/*
 * Copyright (c) 2015-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.coverage;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Formatter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.Section;
import ucar.nc2.Attribute;
import ucar.nc2.constants.AxisType;
import ucar.nc2.constants.CDM;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.dataset.CoordinateAxis;
import ucar.nc2.dataset.CoordinateAxis1D;
import ucar.nc2.dataset.CoordinateAxis1DTime;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.ft2.coverage.adapter.DtCoverage;
import ucar.nc2.ft2.coverage.adapter.DtCoverageAdapter;
import ucar.nc2.ft2.coverage.adapter.DtCoverageCS;
import ucar.nc2.ft2.coverage.adapter.DtCoverageDataset;
import ucar.nc2.ft2.coverage.adapter.GridCS;
import ucar.unidata.util.test.Assert2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;

/**
 * Coverages built with DtCoverageDataset
 *
 * @author caron
 * @since 7/14/2015
 */
@NeedsCdmUnitTest
public class TestDtWithCoverageBuilding {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void testScalarRuntimeCoordinate() throws IOException {

    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1.ncx4";
    try (DtCoverageDataset gds = DtCoverageDataset.open(filename)) {
      Assertions.assertNotNull(gds, filename);

      String gridName = "Pressure_surface";
      DtCoverage grid = gds.findGridByShortName(gridName);
      Assertions.assertNotNull(grid, gridName);

      DtCoverageCS gridCS = grid.getCoordinateSystem();
      Assertions.assertNotNull(gridCS, "Pressure_surface cs");
      Assertions.assertEquals("ucar.nc2.ft2.coverage.adapter.GridCS", gridCS.getClass().getName());

      CoordinateAxis1DTime runAxis = gridCS.getRunTimeAxis();
      Assertions.assertNotNull(runAxis, "runtime axis");
      assert runAxis.isScalar();

      Formatter errlog = new Formatter();
      try (FeatureDatasetCoverage cc = DtCoverageAdapter.factory(gds, errlog)) {
        Assertions.assertNotNull(cc, filename);
        Assertions.assertEquals(1, cc.getCoverageCollections().size());
        CoverageCollection cd = cc.getCoverageCollections().get(0);
        Coverage cov = cd.findCoverage(gridName);
        Assertions.assertNotNull(cov, gridName);

        CoverageCoordAxis cca = cd.findCoordAxis(runAxis.getShortName());
        Assertions.assertNotNull(cca, runAxis.getShortName());
        Assertions.assertEquals(CoverageCoordAxis.Spacing.regularPoint, cca.getSpacing());
      }
    }
  }

  @Test
  public void test2DRuntimeCoordinate() throws IOException {

    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km.ncx4";
    String gridName = "TwoD/Pressure_surface";
    String covName = "Pressure_surface";

    try (DtCoverageDataset gds = DtCoverageDataset.open(filename)) {
      Assertions.assertNotNull(gds, filename);

      DtCoverage grid = gds.findGridByFullName(gridName);
      Assertions.assertNotNull(grid, gridName);

      DtCoverageCS gcs = grid.getCoordinateSystem();
      Assertions.assertNotNull(gcs, "Pressure_surface cs");
      Assertions.assertEquals("ucar.nc2.ft2.coverage.adapter.FmrcCS", gcs.getClass().getName());

      CoordinateAxis1DTime runAxis = gcs.getRunTimeAxis();
      Assertions.assertNotNull(runAxis, "runtime axis");
      assert !runAxis.isScalar();
      Assertions.assertEquals(10, runAxis.getSize());

      CoordinateAxis timeAxis = gcs.getTimeAxis();
      Assertions.assertNotNull(timeAxis, "time axis");
      assert !timeAxis.isScalar();
      Assertions.assertEquals(360, timeAxis.getSize());

      Formatter errlog = new Formatter();
      try (FeatureDatasetCoverage cc = DtCoverageAdapter.factory(gds, errlog)) {
        Assertions.assertNotNull(cc, filename);
        Assertions.assertEquals(1, cc.getCoverageCollections().size()); // LOOK only get 2D
        CoverageCollection cd = cc.findCoverageDataset(FeatureType.FMRC);
        Assertions.assertNotNull(cd, FeatureType.FMRC.toString());

        Coverage cov = cd.findCoverage(gridName);
        Assertions.assertNotNull(cov, gridName);

        CoverageCoordAxis ccaRuntime = cd.findCoordAxis(runAxis.getFullName());
        Assertions.assertNotNull(ccaRuntime, runAxis.getFullName());
        Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, ccaRuntime.getSpacing());

        CoverageCoordAxis ccaTime = cd.findCoordAxis(timeAxis.getFullName());
        Assertions.assertNotNull(ccaTime, timeAxis.getFullName());
        Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, ccaTime.getSpacing());
      }
    }
  }

  @Test
  public void testBestRuntimeCoordinateDtvsGrib() throws IOException {

    String filename = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km.ncx4";
    String gridName = "Best/Geopotential_height_surface";
    String covName = "Geopotential_height_surface";

    try (DtCoverageDataset gds = DtCoverageDataset.open(filename)) {
      Assertions.assertNotNull(gds, filename);

      DtCoverage grid = gds.findGridByFullName(gridName);
      Assertions.assertNotNull(grid, gridName);

      DtCoverageCS gcs = grid.getCoordinateSystem();
      Assertions.assertNotNull(gcs, "getCoordinateSystem");
      Assertions.assertEquals("ucar.nc2.ft2.coverage.adapter.GridCS", gcs.getClass().getName());

      CoordinateAxis1DTime runAxis = gcs.getRunTimeAxis();
      Assertions.assertNotNull(runAxis, "runtime axis");
      assert !runAxis.isScalar();
      Assertions.assertEquals(10, runAxis.getSize());
      double[] runValuesDt = runAxis.getCoordValues();

      CoordinateAxis1DTime timeAxis = (CoordinateAxis1DTime) gcs.getTimeAxis();
      Assertions.assertNotNull(timeAxis, "time axis");
      assert !timeAxis.isScalar();
      Assertions.assertEquals(10, timeAxis.getSize());
      double[] timeValuesDt = timeAxis.getCoordValues();

      try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
        Assertions.assertNotNull(cc, filename);
        Assertions.assertEquals(2, cc.getCoverageCollections().size());
        CoverageCollection cd = cc.findCoverageDataset(FeatureType.GRID);
        Assertions.assertNotNull(cd, FeatureType.GRID.toString());

        Coverage cov = cd.findCoverage(covName);
        Assertions.assertNotNull(cov, gridName);
        CoverageCoordSys csys = cov.getCoordSys();
        Assertions.assertNotNull(csys, "CoverageCoordSys");

        CoverageCoordAxis time = csys.getAxis(AxisType.Time);
        Assertions.assertNotNull(time, AxisType.Time.toString());
        assert !time.isScalar();
        Assertions.assertEquals(10, time.getNcoords());
        double[] timeValuesGrib = time.getValues();
        for (int i = 0; i < time.getNcoords(); i++)
          Assert2.assertNearlyEquals(timeValuesDt[i], timeValuesGrib[i]);

        CoverageCoordAxis runtime = csys.getAxis(AxisType.RunTime);
        Assertions.assertNotNull(runtime, AxisType.RunTime.toString());
        assert !runtime.isScalar();
        Assertions.assertEquals(10, runtime.getNcoords());
        double[] runValuesGrib = runtime.getValues();
        for (int i = 0; i < runtime.getNcoords(); i++)
          Assert2.assertNearlyEquals(runValuesDt[i], runValuesGrib[i]);
      }
    }
  }

  @Test
  public void testGaussianLats() throws IOException {

    String filename = TestDir.cdmUnitTestDir + "formats/grib1/cfs.wmo";

    try (DtCoverageDataset gds = DtCoverageDataset.open(filename)) {
      Assertions.assertNotNull(gds, filename);
      String gridName = "Albedo_surface_1_Month_Average";

      DtCoverage grid = gds.findGridByShortName(gridName);
      Assertions.assertNotNull(grid, gridName);

      DtCoverageCS gcs = grid.getCoordinateSystem();
      Assertions.assertNotNull(gcs, gridName + " cs");
      Assertions.assertEquals("ucar.nc2.ft2.coverage.adapter.GridCS", gcs.getClass().getName());
      GridCS gridCS = (GridCS) gcs;

      CoordinateAxis1D latAxis = gridCS.getYHorizAxis();
      Assertions.assertNotNull(latAxis, "latAxis axis");
      Assertions.assertTrue(!latAxis.isRegular());
      Attribute att = latAxis.findAttribute(CDM.GAUSSIAN);
      Assertions.assertNotNull(att);
      Assertions.assertEquals("true", att.getStringValue());

      Formatter errlog = new Formatter();
      try (FeatureDatasetCoverage cc = DtCoverageAdapter.factory(gds, errlog)) {
        Assertions.assertNotNull(cc, filename);
        Assertions.assertEquals(1, cc.getCoverageCollections().size());
        CoverageCollection cd = cc.getCoverageCollections().get(0);
        Coverage cov = cd.findCoverage(gridName);
        Assertions.assertNotNull(cov, gridName);

        CoverageCoordAxis cca = cd.findCoordAxis(latAxis.getShortName());
        Assertions.assertNotNull(cca, latAxis.getShortName());
        Assertions.assertEquals(CoverageCoordAxis.Spacing.irregularPoint, cca.getSpacing());
      }
    }
  }

  @Test
  public void testBadTimeUnit() throws IOException {
    final String filename = "src/test/data/ucar/nc2/ft/coverage/testBadTimeUnit.nc";

    try (final DtCoverageDataset dtCoverageDataset = DtCoverageDataset.open(filename)) {
      Assertions.assertNotNull(dtCoverageDataset, filename);
      final String gridName = "variable_time_longitude_latitude";

      final DtCoverage grid = dtCoverageDataset.findGridByShortName(gridName);
      Assertions.assertNotNull(grid, gridName);

      // should throw because variable depends on time, which could not be made into coordinate because of bad time unit
      Assertions.assertThrows(InvalidRangeException.class, () -> grid.readDataSection(new Section(), true));
    }
  }
}
