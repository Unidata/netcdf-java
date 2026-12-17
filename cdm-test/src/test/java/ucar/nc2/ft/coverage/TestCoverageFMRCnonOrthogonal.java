/*
 * Copyright (c) 1998-2018 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.ft.coverage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.nc2.VariableSimpleIF;
import ucar.nc2.constants.AxisType;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft.FeatureDatasetFactoryManager;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Formatter;

/**
 * Grib 2D time that is regular, not orthogonal.
 *
 * @author caron
 * @since 10/12/2015.
 */
@NeedsCdmUnitTest
public class TestCoverageFMRCnonOrthogonal {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void testRegularTime2D() throws IOException {
    String filename = TestDir.cdmUnitTestDir + "datasets/NDFD-CONUS-5km/NDFD-CONUS-5km.ncx4";
    String gridName = "Maximum_temperature_height_above_ground_12_Hour_Maximum";
    System.out.printf("file %s coverage %s%n", filename, gridName);

    // FeatureType wantFeatureType, String location, ucar.nc2.util.CancelTask task, Formatter errlog
    Formatter errlog = new Formatter();
    try (FeatureDatasetCoverage fdc =
        (FeatureDatasetCoverage) FeatureDatasetFactoryManager.open(null, filename, null, errlog)) {
      Assertions.assertNotNull(fdc, errlog.toString());

      VariableSimpleIF vs = fdc.getDataVariable(gridName);
      Assertions.assertNotNull(vs, gridName);

      CoverageCollection cc = fdc.findCoverageDataset(FeatureType.FMRC);
      Assertions.assertNotNull(cc, FeatureType.FMRC.toString());

      Coverage cov = cc.findCoverage(gridName);
      Assertions.assertNotNull(cov, gridName);

      int[] expectShape = new int[] {4, 4, 1, 689, 1073};
      Assertions.assertArrayEquals(expectShape, cov.getShape());

      CoverageCoordSys gcs = cov.getCoordSys();
      Assertions.assertNotNull(gcs);

      CoverageCoordAxis reftime = gcs.getAxis(AxisType.RunTime);
      Assertions.assertNotNull(reftime);
      Assertions.assertEquals(4, reftime.getNcoords());
      double[] want = new double[] {0., 12., 24., 36.};
      CompareNetcdf2 cn = new CompareNetcdf2();
      assert cn.compareData("time", reftime.getCoordsAsArray(), Array.makeFromJavaArray(want), false);

      CoverageCoordAxis time = gcs.getTimeAxis();
      Assertions.assertNotNull(time);
      Assertions.assertTrue(time instanceof TimeAxis2DFmrc);
      Assertions.assertEquals(16, time.getNcoords());

      // double[] want = new double[]{108.000000, 132.000000, 156.000000, 180.000000};
      // assert cn.compareData("time", time.getCoordsAsArray(), Array.makeFromJavaArray(want), false);
    }
  }
}
