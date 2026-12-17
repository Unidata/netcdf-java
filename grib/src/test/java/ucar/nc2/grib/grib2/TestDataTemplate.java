/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.grib.grib2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ucar.ma2.DataType;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.unidata.io.InMemoryRandomAccessFile;
import ucar.unidata.io.RandomAccessFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestDataTemplate {
  // Tests reading data using template 5.0
  @Test
  public void testDrs0() throws IOException {
    final String testfile = "../grib/src/test/data/Eumetsat.VerticalPerspective.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Pixel_scene_type");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertTrue(Float.isNaN(data[0]));
      Assertions.assertEquals(101.0, data[584 * 1237 + 632], 1e-6);
    }
  }

  // Tests reading data using template 5.2
  @Test
  public void testDrs2() throws IOException {
    final String testfile = "../grib/src/test/data/ds.snow.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Total_snowfall_surface_6_Hour_Accumulation");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertTrue(Float.isNaN(data[0]));
      Assertions.assertTrue(Float.isNaN(data[1234]));
    }
  }

  // Tests reading data using template 5.3
  @Test
  public void testDrs3() throws IOException {
    final String testfile = "../grib/src/test/data/ds.sky.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Total_cloud_cover_surface");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertTrue(Float.isNaN(data[0]));
      Assertions.assertEquals(23.0, data[37 * 177 + 114], 1e-6);
    }
  }

  // Tests reading data using template 5.40
  @Test
  public void testDrs40() throws IOException {
    final String testfile = "../grib/src/test/data/pdsScale.pds1.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Temperature_isobaric_ens");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertEquals(263.57705688, data[0], 1e-6);
      Assertions.assertEquals(263.70205688, data[1234], 1e-6);
    }
  }

  // Tests reading data using template 5.41
  @Test
  public void testPng() throws IOException {
    final String testfile = "../grib/src/test/data/MRMS_LowLevelCompositeReflectivity_00.50_20141207-072038.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("LowLevelCompositeReflectivity_altitude_above_msl");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertEquals(-99., data[15], 1e-6);
      Assertions.assertEquals(18.5, data[5602228], 1e-6);
    }
  }

  // Tests reading data using template 5.41 with a bitmap
  @Test
  public void testPngBitmap() throws IOException {
    final String testfile = "../grib/src/test/data/HLYA10.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Tornado_Conditional_Intensity_Groups_isobaric");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertEquals(0.36976, data[13], 1e-5);
      Assertions.assertTrue(Double.isNaN(data[15]));
    }
  }

  // Tests reading data using template 5.50002 (second order packing) with a bitmap.
  // Synthetic 72 x 37 grid with 268 missing points, written by ecCodes 2.50.0 (packingType grid_second_order).
  @Test
  public void testDrs50002Bitmap() throws IOException {
    final String testfile = "../grib/src/test/data/drs50002_bitmap.grib2";
    try (NetcdfFile nc = NetcdfFiles.open(testfile)) {
      Variable var = nc.findVariable("Water_temperature_surface");
      float[] data = (float[]) var.read().get1DJavaArray(DataType.FLOAT);

      Assertions.assertEquals(271.14999, data[0], 1e-4);
      Assertions.assertTrue(Float.isNaN(data[370]));
      Assertions.assertEquals(274.84995, data[382], 1e-4);
      Assertions.assertEquals(287.00009, data[2591], 1e-4);
      Assertions.assertTrue(Float.isNaN(data[2663]));
    }
  }

  // Template 5.50002 with a bitmap: a number of data points larger than the grid is rejected
  @Test
  public void testDrs50002BitmapBadDataPoints() throws IOException {
    byte[] bytes = Files.readAllBytes(Paths.get("../grib/src/test/data/drs50002_bitmap.grib2"));
    int drsPos;
    try (RandomAccessFile raf = new InMemoryRandomAccessFile("good", bytes)) {
      drsPos = (int) new Grib2RecordScanner(raf).next().getDataRepresentationSection().getStartingPosition();
    }
    // section 5, octets 6-9: number of data points
    bytes[drsPos + 5] = 0x7f;
    bytes[drsPos + 6] = (byte) 0xff;
    bytes[drsPos + 7] = (byte) 0xff;
    bytes[drsPos + 8] = (byte) 0xff;
    try (RandomAccessFile raf = new InMemoryRandomAccessFile("bad", bytes)) {
      Grib2Record gr = new Grib2RecordScanner(raf).next();
      Assertions.assertThrows(IllegalStateException.class, () -> gr.readData(raf));
    }
  }
}
