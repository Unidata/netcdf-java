/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.geotiff;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.DataType;
import ucar.nc2.dataset.CoordinateAxis1D;
import ucar.nc2.dt.GridCoordSystem;
import ucar.nc2.dt.grid.GridDataset;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.dt.grid.GeoGrid;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.awt.Color;

/**
 * Testing the color palette features of GeotiffWriter
 *
 * @author WeatherGod
 * @since 8/12/2022
 */
public class TestGeoTiffPalette {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  @Test
  public void testCreateColorMap() {
    HashMap<Integer, Color> result = GeotiffWriter.createColorMap(new int[] {10, 3, 145, 4},
        new String[] {"#00AAff", "#151412", "#DE01aB", "#100ABB"});
    HashMap<Integer, Color> expected = new HashMap<Integer, Color>();
    expected.put(10, new Color(0, 170, 255));
    expected.put(3, new Color(21, 20, 18));
    expected.put(145, new Color(222, 1, 171));
    expected.put(4, new Color(16, 10, 187));
    Assertions.assertEquals(expected, result);

    Exception badargs = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      GeotiffWriter.createColorMap(new int[] {10, 3}, new String[] {"#00AAff"});
    });
    Assertions.assertEquals("flag_values and flag_colors must be of equal length", badargs.getMessage());

    Exception badcolor = Assertions.assertThrows(NumberFormatException.class, () -> {
      GeotiffWriter.createColorMap(new int[] {10, 3}, new String[] {"#00AAff", "Yellow"});
    });
    Assertions.assertEquals("For input string: \"Yellow\"", badcolor.getMessage());
  }

  @Test
  public void testSetColorTable() {
    HashMap<Integer, Color> colorMap =
        GeotiffWriter.createColorMap(new int[] {1, 2, 3, 4}, new String[] {"#00AAff", "#151412", "#DE01aB", "#100ABB"});
    GeotiffWriter writer = new GeotiffWriter("dummy.tif");
    writer.setColorTable(colorMap, Color.black);
    int[] resultTable = writer.getColorTable();

    // Explicitly spelling out the RGB channel values [0, 255]
    // because there were some off-by-one errors in initial development.
    int[] expectedRGBs = new int[] {0, 170, 255, // #00AAff
        21, 20, 18, // #151412
        222, 1, 171, // #DE01aB
        16, 10, 187}; // #100ABB

    int[] expectedTable = new int[3 * 256];
    // The colortable uses black for the default color as per above,
    // which translate to RGB values of (255, 255, 255) in the TIFF color notation (see note below).
    // Java arrays are initialized to zero, so we need to fill it with 255 before putting in our table.
    for (int i = 0; i < expectedTable.length; i++) {
      expectedTable[i] = 255;
    }

    // Now put in our color table.
    for (int i = 1; i <= 4; i++) {
      // TIFF ColorTable Channel values are between 0 and (256*256 - 1), inclusively, as per tiff conventions.
      // Java Color Channel values are between 0 and 255, inclusively.
      // Java Channel Value 0 should map to TIFF Channel Value 255
      // 1 should map to 511
      // 2 should map to 767
      // 255 should map to 65535
      Assertions.assertEquals(expectedRGBs[0 + 3 * (i - 1)], colorMap.get(i).getRed());
      expectedTable[0 * 256 + i] = (colorMap.get(i).getRed() + 1) * 256 - 1;

      Assertions.assertEquals(expectedRGBs[1 + 3 * (i - 1)], colorMap.get(i).getGreen());
      expectedTable[1 * 256 + i] = (colorMap.get(i).getGreen() + 1) * 256 - 1;

      Assertions.assertEquals(expectedRGBs[2 + 3 * (i - 1)], colorMap.get(i).getBlue());
      expectedTable[2 * 256 + i] = (colorMap.get(i).getBlue() + 1) * 256 - 1;
    }
    Assertions.assertArrayEquals(expectedTable, resultTable);

    // Also make sure unsetting works, too.
    writer.setColorTable(null);
    resultTable = writer.getColorTable();
    Assertions.assertNull(resultTable);
  }

  @Test
  public void testInputChecks() {
    // Check that exceptions are raised if attempting to write out a grid with a color table, but not for
    // an appropriate dtype.

    GeotiffWriter writer = new GeotiffWriter("should_not_be_made.tif");
    HashMap<Integer, Color> colorMap =
        GeotiffWriter.createColorMap(new int[] {1, 2, 3, 4}, new String[] {"#00AAff", "#151412", "#DE01aB", "#100ABB"});
    int[] colorTable;
    writer.setColorTable(colorMap, Color.black);
    Exception badargs;
    badargs = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      writer.writeGrid(null, false, DataType.BYTE);
    });
    badargs = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      writer.writeGrid(null, null, null, false, DataType.UINT);
    });
    badargs = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      writer.writeGrid(null, null, false, 0, 0, 0, 0, 0, DataType.SHORT);
    });
    badargs = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      writer.writeGrid(null, null, false, 0, 0, 0, 0, 0, DataType.FLOAT);
    });
  }

  @Test
  public void testWritePalette() throws IOException {
    String gridOut = File.createTempFile("temp", null, tempFolder).getAbsolutePath();
    String baseline = "src/test/data/ucar/nc2/geotiff/baseline_palette.tif";
    logger.info("****geotiff palette write {}", gridOut);

    HashMap<Integer, Color> colorMap =
        GeotiffWriter.createColorMap(new int[] {1, 2, 3, 4}, new String[] {"#00AAff", "#151412", "#DE01aB", "#100ABB"});
    int[] colorTable;

    Array dtArray;
    try (GridDataset dataset = GridDataset.open("src/test/data/ucar/nc2/geotiff/categorical.nc")) {
      final GeoGrid grid = dataset.findGridByName("drought");
      assert grid != null;
      final GridCoordSystem gcs = grid.getCoordinateSystem();
      assert gcs != null;
      int rtindex = -1;
      int tindex = -1;
      CoordinateAxis1D timeAxis = gcs.getTimeAxis1D();
      assert timeAxis != null;
      tindex = (int) timeAxis.getSize() - 1; // last one
      dtArray = grid.readDataSlice(rtindex, -1, tindex, 0, -1, -1);

      try (GeotiffWriter writer = new GeotiffWriter(gridOut)) {
        writer.setColorTable(colorMap, Color.black);
        writer.writeGrid(dataset, grid, dtArray, false, DataType.UBYTE);
        colorTable = writer.getColorTable();
      }

      // read it back in to check the tags
      try (GeoTiff geotiff = new GeoTiff(gridOut)) {
        geotiff.read();
        logger.debug("{}", geotiff.showInfo());

        IFDEntry photoTag = geotiff.findTag(Tag.PhotometricInterpretation);
        Assertions.assertNotNull(photoTag);
        Assertions.assertEquals(1, photoTag.count);
        Assertions.assertEquals(3, photoTag.value[0]);

        IFDEntry colorTableTag = geotiff.findTag(Tag.ColorMap);
        Assertions.assertNotNull(colorTableTag);
        Assertions.assertEquals(3 * 256, colorTableTag.count);
        Assertions.assertArrayEquals(colorTable, colorTableTag.value);

        IFDEntry sMinTag = geotiff.findTag(Tag.SMinSampleValue);
        Assertions.assertNotNull(sMinTag);
        Assertions.assertEquals(FieldType.BYTE, sMinTag.type);
        Assertions.assertEquals(1, sMinTag.count);
        Assertions.assertEquals(1, sMinTag.value[0]);

        IFDEntry sMaxTag = geotiff.findTag(Tag.SMaxSampleValue);
        Assertions.assertNotNull(sMaxTag);
        Assertions.assertEquals(FieldType.BYTE, sMaxTag.type);
        Assertions.assertEquals(1, sMaxTag.count);
        Assertions.assertEquals(255, sMaxTag.value[0]);

        // When doing a color paletted geotiff, no assumption is made
        // about the NoData value and is therefore not encoded.
        IFDEntry noDataTag = geotiff.findTag(Tag.GDALNoData);
        Assertions.assertNull(noDataTag);
      }

      // compare files are equal
      File file1 = new File(gridOut);
      File file2 = new File(baseline);

      Assertions.assertTrue(FileUtils.contentEquals(file1, file2));
    }
  }

  @Test
  public void testWritePaletteGreyscale() throws IOException {
    // The "greyscale" mode is a misnomer. It really just means that it performs an
    // certain normalization on the data that can be represented as 1-255, which is
    // typically take as a greyscale, but there is no reason why a color table can't
    // be applied to it as well. This test exercises this.
    // Note that this test does not check the data, only the tags.
    String gridOut = File.createTempFile("temp", null, tempFolder).getAbsolutePath();
    String baseline = "src/test/data/ucar/nc2/geotiff/baseline_palette.tif";
    logger.info("****geotiff palette write {}", gridOut);

    HashMap<Integer, Color> colorMap =
        GeotiffWriter.createColorMap(new int[] {1, 2, 3, 4}, new String[] {"#00AAff", "#151412", "#DE01aB", "#100ABB"});
    int[] colorTable;

    Array dtArray;
    try (GridDataset dataset = GridDataset.open("src/test/data/ucar/nc2/geotiff/categorical.nc")) {
      final GeoGrid grid = dataset.findGridByName("drought");
      assert grid != null;
      final GridCoordSystem gcs = grid.getCoordinateSystem();
      assert gcs != null;
      int rtindex = -1;
      int tindex = -1;
      CoordinateAxis1D timeAxis = gcs.getTimeAxis1D();
      assert timeAxis != null;
      tindex = (int) timeAxis.getSize() - 1; // last one
      dtArray = grid.readDataSlice(rtindex, -1, tindex, 0, -1, -1);

      try (GeotiffWriter writer = new GeotiffWriter(gridOut)) {
        writer.setColorTable(colorMap, Color.black);
        writer.writeGrid(dataset, grid, dtArray, true, DataType.UBYTE);
        colorTable = writer.getColorTable();
      }

      // read it back in to check the tags
      try (GeoTiff geotiff = new GeoTiff(gridOut)) {
        geotiff.read();
        logger.debug("{}", geotiff.showInfo());

        IFDEntry photoTag = geotiff.findTag(Tag.PhotometricInterpretation);
        Assertions.assertNotNull(photoTag);
        Assertions.assertEquals(1, photoTag.count);
        Assertions.assertEquals(3, photoTag.value[0]);

        IFDEntry colorTableTag = geotiff.findTag(Tag.ColorMap);
        Assertions.assertNotNull(colorTableTag);
        Assertions.assertEquals(3 * 256, colorTableTag.count);
        Assertions.assertArrayEquals(colorTable, colorTableTag.value);

        // For backwards-compatibility, the min/max/nodata tags are not recorded.
        // There is no reason why this has to be the case.
        IFDEntry sMinTag = geotiff.findTag(Tag.SMinSampleValue);
        Assertions.assertNull(sMinTag);
        IFDEntry sMaxTag = geotiff.findTag(Tag.SMaxSampleValue);
        Assertions.assertNull(sMaxTag);

        // When doing a color paletted geotiff, no assumption is made
        // about the NoData value and is therefore not encoded.
        IFDEntry noDataTag = geotiff.findTag(Tag.GDALNoData);
        Assertions.assertNull(noDataTag);
      }
    }
  }

}
