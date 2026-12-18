/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib.grib2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.Dimension;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.unidata.geoloc.projection.RotatedPole;
import java.lang.invoke.MethodHandles;

/**
 * Test reading GRIB2 files with {@link RotatedPole} projections.
 * 
 * @author Ben Caradoc-Davies (Transient Software Limited)
 */
public class TestRotatedPole {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  /**
   * Tolerance for floating point comparisons.
   */
  public static final double DELTA = 1e-6;

  /**
   * Test reading an RAP native GRIB2 file with a GDS template 32769
   * {@link RotatedPole} projection.
   */
  @Test
  public void testRapNative() throws Exception {
    try (NetcdfFile nc = NetcdfFiles.open("../grib/src/test/data/rap-native.grib2")) {
      Assertions.assertNotNull(nc);
      // check dimensions
      Dimension rlonDim = nc.findDimension("rlon");
      Assertions.assertNotNull(rlonDim);
      Assertions.assertEquals(7, rlonDim.getLength());
      Dimension rlatDim = nc.findDimension("rlat");
      Assertions.assertNotNull(rlatDim);
      Assertions.assertEquals(5, rlatDim.getLength());
      Dimension timeDim = nc.findDimension("time");
      Assertions.assertNotNull(timeDim);
      Assertions.assertEquals(1, timeDim.getLength());
      // check coordinate variables
      Variable rlonVar = nc.findVariable("rlon");
      Assertions.assertNotNull(rlonVar);
      Assertions.assertEquals(1, rlonVar.getDimensions().size());
      Assertions.assertEquals(rlonDim, rlonVar.getDimensions().get(0));
      Assertions.assertEquals("grid_longitude", rlonVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("degrees", rlonVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new float[] {-30, -20, -10, 0, 10, 20, 30},
          (float[]) rlonVar.read().copyTo1DJavaArray(), (float) DELTA);
      Variable rlatVar = nc.findVariable("rlat");
      Assertions.assertNotNull(rlatVar);
      Assertions.assertEquals(1, rlatVar.getDimensions().size());
      Assertions.assertEquals(rlatDim, rlatVar.getDimensions().get(0));
      Assertions.assertEquals("grid_latitude", rlatVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("degrees", rlatVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new float[] {-20, -10, 0, 10, 20}, (float[]) rlatVar.read().copyTo1DJavaArray(),
          (float) DELTA);
      Variable timeVar = nc.findVariable("time");
      Assertions.assertNotNull(timeVar);
      Assertions.assertEquals(1, timeVar.getDimensions().size());
      Assertions.assertEquals(timeDim, timeVar.getDimensions().get(0));
      Assertions.assertEquals("time", timeVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("Hour since 2016-04-25T22:00:00Z", timeVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new double[] {0}, (double[]) timeVar.read().copyTo1DJavaArray(), DELTA);
      // check projection variable
      Variable projVar = nc.findVariable("RotatedLatLon32769_Projection");
      Assertions.assertNotNull(projVar);
      Assertions.assertEquals("rotated_latitude_longitude",
          projVar.findAttribute("grid_mapping_name").getStringValue());
      Assertions.assertEquals(74.0, projVar.findAttribute("grid_north_pole_longitude").getNumericValue().doubleValue(),
          DELTA);
      Assertions.assertEquals(36.0, projVar.findAttribute("grid_north_pole_latitude").getNumericValue().doubleValue(),
          DELTA);
      // check data variable
      Variable dataVar = nc.findVariable("TMP_P0_L100_GLC0_surface");
      Assertions.assertNotNull(dataVar);
      Assertions.assertEquals("RotatedLatLon32769_Projection", dataVar.findAttribute("grid_mapping").getStringValue());
      Assertions.assertEquals("K", dataVar.findAttribute("units").getStringValue());
      Assertions.assertEquals(3, dataVar.getDimensions().size());
      Assertions.assertEquals(timeDim, dataVar.getDimensions().get(0));
      Assertions.assertEquals(rlatDim, dataVar.getDimensions().get(1));
      Assertions.assertEquals(rlonDim, dataVar.getDimensions().get(2));
      Assertions.assertArrayEquals(
          new float[] {300, 299, 298, 297, 296, 295, 294, 299, 300, 299, 298, 297, 296, 295, 298, 299, 300, 299, 298,
              297, 296, 297, 298, 299, 300, 299, 298, 297, 296, 297, 298, 299, 300, 299, 298},
          (float[]) dataVar.read().copyTo1DJavaArray(), (float) DELTA);
    }
  }

  /**
   * Test reading a COSMO EU GRIB2 file with a GDS template 1
   * {@link RotatedPole} projection.
   */
  @Test
  public void testCosmoEu() throws Exception {
    try (NetcdfFile nc = NetcdfFiles.open("../grib/src/test/data/cosmo-eu.grib2")) {
      Assertions.assertNotNull(nc);
      // check dimensions
      Dimension rlonDim = nc.findDimension("rlon");
      Assertions.assertNotNull(rlonDim);
      Assertions.assertEquals(5, rlonDim.getLength());
      Dimension rlatDim = nc.findDimension("rlat");
      Assertions.assertNotNull(rlatDim);
      Assertions.assertEquals(5, rlatDim.getLength());
      Dimension timeDim = nc.findDimension("time");
      Assertions.assertNotNull(timeDim);
      Assertions.assertEquals(1, timeDim.getLength());
      // check coordinate variables
      Variable rlonVar = nc.findVariable("rlon");
      Assertions.assertNotNull(rlonVar);
      Assertions.assertEquals(1, rlonVar.getDimensions().size());
      Assertions.assertEquals(rlonDim, rlonVar.getDimensions().get(0));
      Assertions.assertEquals("grid_longitude", rlonVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("degrees", rlonVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new float[] {-18, -8, 2, 12, 22}, (float[]) rlonVar.read().copyTo1DJavaArray(),
          (float) DELTA);
      Variable rlatVar = nc.findVariable("rlat");
      Assertions.assertNotNull(rlatVar);
      Assertions.assertEquals(1, rlatVar.getDimensions().size());
      Assertions.assertEquals(rlatDim, rlatVar.getDimensions().get(0));
      Assertions.assertEquals("grid_latitude", rlatVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("degrees", rlatVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new float[] {-20, -10, 0, 10, 20}, (float[]) rlatVar.read().copyTo1DJavaArray(),
          (float) DELTA);
      Variable timeVar = nc.findVariable("time");
      Assertions.assertNotNull(timeVar);
      Assertions.assertEquals(1, timeVar.getDimensions().size());
      Assertions.assertEquals(timeDim, timeVar.getDimensions().get(0));
      Assertions.assertEquals("time", timeVar.findAttribute("standard_name").getStringValue());
      Assertions.assertEquals("Hour since 2010-03-29T00:00:00Z", timeVar.findAttribute("units").getStringValue());
      Assertions.assertArrayEquals(new double[] {0}, (double[]) timeVar.read().copyTo1DJavaArray(), DELTA);
      // check projection variable
      Variable projVar = nc.findVariable("RotatedLatLon_Projection");
      Assertions.assertNotNull(projVar);
      Assertions.assertEquals("rotated_latitude_longitude",
          projVar.findAttribute("grid_mapping_name").getStringValue());
      Assertions.assertEquals(-170.0,
          projVar.findAttribute("grid_north_pole_longitude").getNumericValue().doubleValue(), DELTA);
      Assertions.assertEquals(40.0, projVar.findAttribute("grid_north_pole_latitude").getNumericValue().doubleValue(),
          DELTA);
      // check data variable
      Variable dataVar = nc.findVariable("Snow_depth_water_equivalent_surface");
      Assertions.assertNotNull(dataVar);
      Assertions.assertEquals("RotatedLatLon_Projection", dataVar.findAttribute("grid_mapping").getStringValue());
      Assertions.assertEquals("kg.m-2", dataVar.findAttribute("units").getStringValue());
      Assertions.assertEquals(3, dataVar.getDimensions().size());
      Assertions.assertEquals(timeDim, dataVar.getDimensions().get(0));
      Assertions.assertEquals(rlatDim, dataVar.getDimensions().get(1));
      Assertions.assertEquals(rlonDim, dataVar.getDimensions().get(2));
      Assertions.assertArrayEquals(new float[] {100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113,
          114, 115, 116, 117, 118, 119, 120, 121, 122, 123, 124}, (float[]) dataVar.read().copyTo1DJavaArray(),
          (float) DELTA);
    }
  }

}
