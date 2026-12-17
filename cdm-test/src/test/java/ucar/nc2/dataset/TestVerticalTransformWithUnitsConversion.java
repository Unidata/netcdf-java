/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.dataset;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.ArrayDouble;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.dt.grid.GeoGrid;
import ucar.nc2.dt.grid.GridDataset;
import ucar.unidata.geoloc.LatLonPoint;
import ucar.unidata.geoloc.ProjectionImpl;
import ucar.unidata.geoloc.ProjectionPoint;
import ucar.unidata.geoloc.vertical.VerticalTransform;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * 
 * Sometimes all the vars required in the vertical transformation may not have coherent units.
 * This parameterized unit test tests those transformations that make unit checks:
 * - AtmosSigma
 * - HybridSigma (with P param and with AP param)
 * 
 * 
 * @author mhermida
 *
 */
@NeedsCdmUnitTest
public class TestVerticalTransformWithUnitsConversion {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private String sameUnitsFile;
  private String diffUnitsFile;
  private LatLonPoint point;
  private String var;

  

  public static Collection<Object[]> data() {
    Object[][] data = new Object[][] {
        {TestDir.cdmUnitTestDir + "transforms/idv_sigma.ncml", "/share/testdata/cdmUnitTest/transforms/idv_sigma.nc",
            LatLonPoint.create(52.85, 27.56), "VNK201302"}, // AtmosSigma
        {TestDir.cdmUnitTestDir + "transforms/HybridSigmaPressure.nc",
            "/share/testdata/cdmUnitTest/transforms/HybridSigmaPressure.ncml", LatLonPoint.create(40.019, -105.293),
            "T"}, // HybridSigma with P
        {TestDir.cdmUnitTestDir + "transforms/HIRLAMhybrid.ncml",
            "/share/testdata/cdmUnitTest/transforms/HIRLAMhybrid_hPa.ncml", LatLonPoint.create(42.86, -8.55),
            "Relative_humidity_hybrid"} // HybridSigma with AP
    };

    return Arrays.asList(data);
  }


  @ParameterizedTest(name = "{0}")
  @MethodSource("data")
  public void shouldGetSameVerticalProfile(String sameUnitsFile, String diffUnitsFile, LatLonPoint point,
      String var) throws IOException, InvalidRangeException {
    this.sameUnitsFile = sameUnitsFile;
      this.diffUnitsFile = diffUnitsFile;
      this.point = point;
      this.var = var;
    System.out.printf("Open %s%n", sameUnitsFile);
    DatasetUrl durl = DatasetUrl.findDatasetUrl(sameUnitsFile);
    NetcdfDataset dsGood = NetcdfDataset.acquireDataset(durl, true, null);
    GridDataset gdsGood = new GridDataset(dsGood);

    GeoGrid gridGood = gdsGood.findGridByName(var);
    ProjectionImpl proj = gridGood.getProjection();
    ProjectionPoint pp = proj.latLonToProj(point);

    double[] dataGood = getVertTransformationForPoint(pp, 0, gridGood);

    NetcdfDataset dsDiff = NetcdfDataset.acquireDataset(durl, true, null);
    GridDataset gdsDiff = new GridDataset(dsDiff);

    GeoGrid gridDiff = gdsDiff.findGridByName(var);
    proj = gridDiff.getProjection();
    pp = proj.latLonToProj(point);

    double[] dataDiff = getVertTransformationForPoint(pp, 0, gridDiff);

    assertArrayEquals(dataGood, dataDiff, 0.00001);

  }

  private double[] getVertTransformationForPoint(ProjectionPoint point, int timeIndex, GeoGrid grid)
      throws IOException, InvalidRangeException {

    VerticalTransform vt = grid.getCoordinateSystem().getVerticalTransform();
    // System.out.println(vt.isTimeDependent());
    int[] pointIndices = new int[] {0, 0};

    grid.getCoordinateSystem().findXYindexFromCoord(point.getX(), point.getY(), pointIndices);

    ArrayDouble.D1 dataArr = vt.getCoordinateArray1D(timeIndex, pointIndices[0], pointIndices[1]);

    return (double[]) dataArr.copyTo1DJavaArray();
  }

}
