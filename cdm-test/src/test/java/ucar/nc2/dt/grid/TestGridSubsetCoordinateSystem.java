/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.dt.grid;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Range;
import ucar.nc2.Dimension;
import ucar.nc2.dataset.CoordinateAxis;
import ucar.nc2.dataset.CoordinateSystem;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.nc2.dataset.VariableDS;
import ucar.nc2.dt.GridCoordSystem;
import ucar.nc2.dt.GridDatatype;
import ucar.nc2.grib.collection.Grib;
import ucar.nc2.util.DebugFlagsImpl;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test Grid CoordSystem and subsets are ok
 *
 * @author caron
 * @since 4/11/2015
 */
@NeedsCdmUnitTest
public class TestGridSubsetCoordinateSystem {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result
        .add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/tp/GFS_Global_onedeg_ana_20150326_0600.grib2.ncx4",
            "Temperature_sigma"}); // SRC // TP
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/tp/GFSonedega.ncx4", "Pressure_surface"}); // TP
    result.add(
        new Object[] {TestDir.cdmUnitTestDir + "gribCollections/rdavm/ds083.2/grib1/2001/ds083.2_Aggregation-2001.ncx4",
            "Temperature_surface"}); // TP
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/rdavm/ds083.2/grib1/ds083.2_Aggregation.ncx4",
        "Temperature_surface"});
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4",
        "Best/Soil_temperature_depth_below_surface_layer"}); // TwoD Best
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4",
        "TwoD/Soil_temperature_depth_below_surface_layer"}); // TwoD
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/rdavm/ds627.1/yearPartition-1979.ncx4",
        "Runoff_surface_12_Hour_Average"}); // MRSTC

    // result.add(new Object[]{"B:/ncdc/0409/narr/Narr_A_fc.ncx4", "Accum_snow_surface"});
    // result.add(new Object[]{"B:/ncdc/0409/narr/Narr_A_fc.ncx4",
    // "Convective_cloud_cover_entire_atmosphere_3_Hour_Average"}); // need more than one time/reftime

    return result;
  }

  String filename, gridName;

  

  // has runtime(time), time(time)
  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testGridDomain(String filename, String gridName) throws Exception {
    this.filename = filename;
      this.gridName = gridName;
    System.err.printf("%nOpen %s grid='%s'%n", filename, gridName);
    Grib.setDebugFlags(new DebugFlagsImpl("Grib/indexOnly"));
    try (GridDataset dataset = GridDataset.open(filename)) {
      GeoGrid grid = dataset.findGridByName(gridName);
      GridCoordSystem gcs = grid.getCoordinateSystem();
      System.err.printf("%s%n", gcs);
      testDomain("original grid", grid.getDimensions(), gcs.getCoordinateAxes());

      GridDatatype gridSubset = grid.makeSubset(null, null, new Range(0, 0), null, null, null);
      GridCoordSystem gcsSubset = gridSubset.getCoordinateSystem();
      System.err.printf("%s%n", gcsSubset);
      testDomain("subset grid", gridSubset.getDimensions(), gcsSubset.getCoordinateAxes());

    } finally {
      Grib.setDebugFlags(new DebugFlagsImpl(""));
    }
  }

  private void testDomain(String which, List<Dimension> domain, List<CoordinateAxis> axes) {
    for (CoordinateAxis axis : axes) {
      List<Dimension> dims = axis.getDimensions();
      for (Dimension d : dims)
        if (!domain.contains(d)) {
          System.err.printf("    %s: illegal dimension '%s' in axis %s%n", which, d.getFullName(),
              axis.getNameAndDimensions());
          assert false;
        }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testCoordinateSystemDomain(String filename, String gridName) throws Exception {
    this.filename = filename;
      this.gridName = gridName;
    System.err.printf("%nOpen %s grid='%s'%n", filename, gridName);
    Grib.setDebugFlags(new DebugFlagsImpl("Grib/indexOnly"));

    try (NetcdfDataset ncd = NetcdfDatasets.openDataset(filename)) {
      Assertions.assertNotNull(ncd, filename);
      VariableDS vds = (VariableDS) ncd.findVariable(gridName);
      Assertions.assertNotNull(vds, gridName);
      for (CoordinateSystem cs : vds.getCoordinateSystems()) {
        System.err.printf("  CoordinateSystem= '%s'%n", cs);
        testDomain("CoordinateSystem ", vds.getDimensions(), cs.getCoordinateAxes());
      }

    } finally {
      Grib.setDebugFlags(new DebugFlagsImpl(""));
    }
  }

}
