/* Copyright Unidata */
package ucar.nc2.ft.coverage;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.Coverage;
import ucar.nc2.ft2.coverage.CoverageCoordSys;
import ucar.nc2.ft2.coverage.CoverageCollection;
import ucar.nc2.ft2.coverage.FeatureDatasetCoverage;
import ucar.nc2.ft2.coverage.CoverageDatasetFactory;
import ucar.nc2.ft2.coverage.GeoReferencedArray;
import ucar.nc2.ft2.coverage.HorizCoordSys;
import ucar.nc2.ft2.coverage.SubsetParams;
import ucar.nc2.util.Misc;
import ucar.nc2.util.Optional;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;

/**
 * Created by John on 9/11/2015.
 */
@NeedsCdmUnitTest
public class TestCoverageHorizStride {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void testBestStride() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4";
    String covName = "Ozone_Mixing_Ratio_isobaric";
    System.out.printf("Test Dataset %s%n", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(gcs, "gcs");
      Coverage cover = gcs.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);
      CoverageCoordSys csys = cover.getCoordSys();
      int[] csysShape = csys.getShape();
      System.out.printf("csys shape = %s%n", Arrays.toString(csysShape));

      SubsetParams params = new SubsetParams().setHorizStride(2);
      Optional<CoverageCoordSys> opt = csys.subset(params);
      if (!opt.isPresent()) {
        System.out.printf("err=%s%n", opt.getErrorMessage());
        assert false;
      }

      CoverageCoordSys subsetCoordSys = opt.get();
      int[] subsetShape = subsetCoordSys.getShape();
      System.out.printf("csysSubset shape = %s%n", Arrays.toString(subsetShape));

      int n = csysShape.length;
      csysShape[n - 1] = (csysShape[n - 1] + 1) / 2;
      csysShape[n - 2] = (csysShape[n - 2] + 1) / 2;

      Assertions.assertArrayEquals(csysShape, subsetShape);
    }
  }

  @Test
  public void TestGribCurvilinearHorizStride() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "ft/fmrc/rtofs/ofs.20091122/ofs_atl.t00z.F024.grb.grib2"; // GRIB
                                                                                                         // Curvilinear
    System.out.printf("open %s%n", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertNotNull(gds, endpoint);
      Assertions.assertEquals(FeatureType.CURVILINEAR, gds.getCoverageType());

      HorizCoordSys hcs = gds.getHorizCoordSys();
      Assertions.assertNotNull(hcs, endpoint);
      Assertions.assertTrue(!hcs.isProjection(), endpoint);
      Assertions.assertNull(hcs.getTransform(), endpoint);

      String covName = "Mixed_layer_depth_surface";
      Coverage coverage = gds.findCoverage(covName);
      Assertions.assertNotNull(coverage, covName);
      CoverageCoordSys csys = coverage.getCoordSys();
      int[] csysShape = csys.getShape();
      System.out.printf("csys shape = %s%n", Arrays.toString(csysShape));

      SubsetParams params = new SubsetParams().set(SubsetParams.timePresent, true).setHorizStride(2);
      Optional<CoverageCoordSys> opt = csys.subset(params);
      if (!opt.isPresent()) {
        System.out.printf("err=%s%n", opt.getErrorMessage());
        assert false;
      }

      CoverageCoordSys subsetCoordSys = opt.get();
      int[] subsetShape = subsetCoordSys.getShape();
      System.out.printf("csysSubset shape = %s%n", Arrays.toString(subsetShape));

      int n = csysShape.length;
      csysShape[n - 1] = (csysShape[n - 1] + 1) / 2;
      csysShape[n - 2] = (csysShape[n - 2] + 1) / 2;

      Assertions.assertArrayEquals(csysShape, subsetShape);

      ///////////////////////////
      GeoReferencedArray geo = coverage.readData(params);
      System.out.printf("CoordSysForData shape=%s%n", Arrays.toString(geo.getCoordSysForData().getShape()));

      Array data = geo.getData();
      System.out.printf("data shape=%s%n", Arrays.toString(data.getShape()));
      Assertions.assertArrayEquals(csysShape, data.getShape());
    }
  }
}
