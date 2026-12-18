/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.ft.coverage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.AxisType;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft2.coverage.*;
import ucar.unidata.util.test.category.NeedsRdaData;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * testing non-othogonal 2D time coords
 *
 * @author caron
 * @since 1/6/2016.
 */
@NeedsRdaData
public class TestGribCoverageOrth {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private static String topdir = "D:/work/rdavm/";

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();
    result.add(new Object[] {topdir + "ds277.6/monthly/ds277.6.ncx4"});
    return result;
  }

  String filename;

  

  @Disabled("files not present")
  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testGridCoverageDatasetFmrc(String filename) throws IOException, InvalidRangeException {
    this.filename = filename;
    System.out.printf("%s%n", filename);
    try (FeatureDatasetCoverage fdc = CoverageDatasetFactory.open(filename)) {
      Assertions.assertNotNull(fdc, filename);
      CoverageCollection cc = fdc.findCoverageDataset(FeatureType.GRID);
      Assertions.assertNotNull(cc, FeatureType.GRID.toString());

      System.out.printf(" %s type=%s%n", cc.getName(), cc.getCoverageType());
      for (CoverageCoordSys coordSys : cc.getCoordSys()) {
        Assertions.assertTrue(coordSys.isTime2D(coordSys.getAxis(AxisType.RunTime)));
        Assertions.assertTrue(coordSys.isTime2D(coordSys.getTimeAxis()));
      }

      for (CoverageCoordAxis axis : cc.getCoordAxes()) {
        if (axis.getAxisType().isTime())
          System.out.printf("  %12s %10s %5d %10s %s%n", axis.getName(), axis.getAxisType(), axis.getNcoords(),
              axis.getDependenceType(), axis.getSpacing());
      }
    }
  }
}
