/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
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
import ucar.ma2.InvalidRangeException;
import ucar.ma2.MAMath;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.dataset.CoordinateAxis;
import ucar.nc2.dataset.CoordinateAxis2D;
import ucar.nc2.dt.GridDatatype;
import ucar.nc2.dt.grid.GridDataset;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.util.CompareNetcdf2;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * GeotiffWriter writing geotiffs
 *
 * @author caron
 * @since 7/31/2014
 */
@NeedsCdmUnitTest
public class TestGeoTiffWriter {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    for (int greyscale = 0; greyscale < 2; greyscale++) {
      result.add(
          new Object[] {TestDir.cdmUnitTestDir + "gribCollections/tp/GFS_Global_onedeg_ana_20150326_0600.grib2.ncx4",
              FeatureType.GRID, "Temperature_sigma", greyscale == 1}); // SRC // TP
      result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/tp/GFSonedega.ncx4", FeatureType.GRID,
          "Pressure_surface", greyscale == 1}); // TP
      result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4", FeatureType.GRID,
          "Best/Soil_temperature_depth_below_surface_layer", greyscale == 1}); // TwoD Best
      result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4", FeatureType.FMRC,
          "TwoD/Soil_temperature_depth_below_surface_layer", greyscale == 1}); // TwoD

      result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/testCFwriter.nc", FeatureType.GRID, "Temperature",
          greyscale == 1});

      // This file is unique in that it is lambert conformal with yaxis flipped (South to North).
      // Also, this drought data is stored as integers (the other test data above are floats).
      // This will check that the compatibility shim is still forcing the data
      // to floats when greyscale is false and not specifying the dtype.
      result.add(
          new Object[] {"src/test/data/ucar/nc2/geotiff/categorical.nc", FeatureType.GRID, "drought", greyscale == 1});
    }

    return result;
  }

  private String filename, field;
  private FeatureType type;
  private boolean greyscale;

  

  @ParameterizedTest(name = "{0}-{3}")
  @MethodSource("getTestParameters")
  public void testWriteCoverage(String filename, FeatureType type, String field, boolean greyscale) throws IOException, InvalidRangeException {
    this.filename = filename;
      this.type = type;
      this.field = field;
      this.greyscale = greyscale;
    String gridOut = File.createTempFile("temp", null, tempFolder).getAbsolutePath();
    logger.debug("geotiff read grid {} ({}) from {} write {} greyscale {}", field, type, filename, gridOut, greyscale);

    Array dtArray;
    float missingVal;
    MAMath.MinMax minmax;

    // When not explicitly specifying the dtype in the writeGrid() call,
    // the code will fall back to old behavior and cast the data as floats
    // when greyscale is false. greyscale==true always produces unsigned bytes.
    FieldType expectedFieldType = greyscale ? FieldType.BYTE : FieldType.FLOAT;

    // Float, signed, unsigned (future-proofing for when we expand expected field types)
    int expectedSampleFormat = expectedFieldType.code >= 6 ? expectedFieldType.code == 11 ? 3 : 2 : 1;

    try (GridDataset gds = GridDataset.open(filename)) {
      GridDatatype grid = gds.findGridByName(field);
      assert grid != null;
      int rtindex = -1;
      int tindex = -1;
      CoordinateAxis timeAxis = grid.getCoordinateSystem().getTimeAxis();
      if (timeAxis instanceof CoordinateAxis2D) {
        int[] shape = timeAxis.getShape();
        rtindex = shape[0] - 1;
        tindex = shape[1] - 1;
      } else {
        CoordinateAxis rtimeAxis = grid.getCoordinateSystem().getRunTimeAxis();
        if (rtimeAxis != null)
          rtindex = (int) rtimeAxis.getSize() - 1; // last one
        timeAxis = grid.getCoordinateSystem().getTimeAxis1D();
        if (timeAxis != null)
          tindex = (int) timeAxis.getSize() - 1; // last one
      }
      dtArray = grid.readDataSlice(rtindex, -1, tindex, 0, -1, -1);
      minmax = grid.getMinMaxSkipMissingData(dtArray);
      missingVal = (float) minmax.min - 1.f;

      try (GeotiffWriter writer = new GeotiffWriter(gridOut)) {
        writer.writeGrid(gds, grid, dtArray, greyscale);
      }
    }

    // read it back in
    try (GeoTiff geotiff = new GeoTiff(gridOut)) {
      geotiff.read();
      logger.debug("{}", geotiff.showInfo());

      IFDEntry photoTag = geotiff.findTag(Tag.PhotometricInterpretation);
      Assertions.assertNotNull(photoTag);
      Assertions.assertEquals(1, photoTag.count);
      Assertions.assertEquals(1, photoTag.value[0]);

      if (!greyscale) {
        IFDEntry sMinTag = geotiff.findTag(Tag.SMinSampleValue);
        Assertions.assertNotNull(sMinTag);
        Assertions.assertEquals(1, sMinTag.count);
        // In the Writer, the min/max values are cast to floats before encoding
        Assertions.assertEquals(minmax.min, (float) sMinTag.valueD[0], 0.0);

        IFDEntry sMaxTag = geotiff.findTag(Tag.SMaxSampleValue);
        Assertions.assertNotNull(sMaxTag);
        Assertions.assertEquals(1, sMaxTag.count);
        Assertions.assertEquals(minmax.max, (float) sMaxTag.valueD[0], 0.0);

        IFDEntry noDataTag = geotiff.findTag(Tag.GDALNoData);
        // Technically, it would be ambiguous what was intended due to the
        // backwards compatibility shim, so FLOATS still get NoData tags.
        Assertions.assertNotNull(noDataTag);
        Assertions.assertEquals(String.valueOf(missingVal), noDataTag.valueS);

        // Right now, this is the only case where the SampleFormat tag is written.
        // There is no reason why this has to be the case.
        IFDEntry sTypeTag = geotiff.findTag(Tag.SampleFormat);
        Assertions.assertNotNull(sTypeTag);
        Assertions.assertEquals(expectedSampleFormat, sTypeTag.value[0]);
      } else {
        IFDEntry sMinTag = geotiff.findTag(Tag.SMinSampleValue);
        Assertions.assertNull(sMinTag);

        IFDEntry sMaxTag = geotiff.findTag(Tag.SMaxSampleValue);
        Assertions.assertNull(sMaxTag);

        IFDEntry noDataTag = geotiff.findTag(Tag.GDALNoData);
        Assertions.assertNull(noDataTag);
      }

      IFDEntry sSizeTag = geotiff.findTag(Tag.BitsPerSample);
      Assertions.assertNotNull(sSizeTag);
      Assertions.assertEquals(expectedFieldType.size * 8, sSizeTag.value[0]);

      String gridOut2 = File.createTempFile("temp", null, tempFolder).getAbsolutePath();
      logger.debug("geotiff2 read coverage {} write {} greyscale {}", filename, gridOut2, greyscale);

      GeoReferencedArray covArray;
      try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(filename)) {
        assert cc != null;
        CoverageCollection gcd = cc.findCoverageDataset(type);
        Assertions.assertNotNull(gcd, type.toString());

        int pos = field.indexOf("/");
        String covName = (pos > 0) ? field.substring(pos + 1) : field;

        Coverage coverage = gcd.findCoverage(covName);
        Assertions.assertNotNull(coverage, covName);
        CoverageCoordAxis1D z = (CoverageCoordAxis1D) coverage.getCoordSys().getZAxis();
        SubsetParams params = new SubsetParams().set(SubsetParams.timePresent, true);
        if (z != null)
          params.set(SubsetParams.vertCoord, z.getCoordMidpoint(0));
        covArray = coverage.readData(params);

        try (GeotiffWriter writer = new GeotiffWriter(gridOut2)) {
          writer.writeGrid(covArray, greyscale);
        }
      }

      CompareNetcdf2.compareData(field, dtArray, covArray.getData());

      // read it back in
      try (GeoTiff geotiff2 = new GeoTiff(gridOut2)) {
        geotiff2.read();
        logger.debug("{}", geotiff2.showInfo());

        Formatter out = new Formatter();
        CompareNetcdf2.compareLists(geotiff.getTags(), geotiff2.getTags(), out);
        logger.debug("{}", out.toString());
      }

      // compare file s are equal
      File file1 = new File(gridOut);
      File file2 = new File(gridOut2);

      assert FileUtils.contentEquals(file1, file2);
    }
  }
}
