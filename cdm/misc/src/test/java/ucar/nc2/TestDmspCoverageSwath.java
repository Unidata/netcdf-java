/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2;

import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.DataType;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.util.Optional;
import ucar.unidata.geoloc.LatLonRect;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/** Test DMSP swath data as coverage */
@NeedsCdmUnitTest
public class TestDmspCoverageSwath {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void TestCoverageSize() throws IOException, InvalidRangeException {
    String endpoint = TestDir.cdmUnitTestDir + "formats/dmsp/F14200307192230.s.OIS";
    logger.debug("open {}", endpoint);

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      assert cc != null;
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);
      Assertions.assertNotNull(gds, endpoint);
      Assertions.assertEquals(FeatureType.SWATH, gds.getCoverageType());

      String covName = "visibleImagery";
      Coverage cover = gds.findCoverage(covName);
      Assertions.assertNotNull(cover, covName);

      int[] shape = cover.getShape();
      logger.debug("{}", Arrays.toString(shape));
      Assertions.assertArrayEquals(new int[] {1631, 1465}, shape);

      long size = cover.getSizeInBytes();
      Assertions.assertEquals(1631 * 1465 * DataType.USHORT.getSize(), size);

      CoverageCoordSys csys = cover.getCoordSys();
      LatLonRect llbb = gds.getLatlonBoundingBox();
      Assertions.assertNotNull(llbb, "getLatlonBoundingBox");
      logger.debug("llbb={} ({})", llbb.toString2(), llbb);

      SubsetParams subset = new SubsetParams().setLatLonBoundingBox(gds.getLatlonBoundingBox()); // should be the same!
      Optional<CoverageCoordSys> opt = csys.subset(subset);
      Assertions.assertTrue(opt.isPresent());

      CoverageCoordSys csyss = opt.get();
      Assertions.assertEquals(csys.getXAxis().getNcoords(), csyss.getXAxis().getNcoords());
      Assertions.assertEquals(csys.getYAxis().getNcoords(), csyss.getYAxis().getNcoords());

      GeoReferencedArray geo = cover.readData(subset);
      Array data = geo.getData();
      logger.debug("{}", Arrays.toString(data.getShape()));
    }
  }
}
