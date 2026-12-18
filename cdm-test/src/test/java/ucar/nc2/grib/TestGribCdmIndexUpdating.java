/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import thredds.featurecollection.FeatureCollectionConfig;
import thredds.featurecollection.FeatureCollectionType;
import thredds.inventory.CollectionUpdateType;
import ucar.nc2.Dimension;
import ucar.nc2.Group;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.nc2.grib.collection.GribCdmIndex;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test GribCdmIndex scanning
 *
 * @author caron
 * @since 10/15/2014
 */
@NeedsCdmUnitTest
public class TestGribCdmIndexUpdating {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    // file partition
    String dataDir = TestDir.cdmUnitTestDir + "gribCollections/changing/filePartition/";
    FeatureCollectionConfig config = new FeatureCollectionConfig("TestGribCdmIndex", "changing/filePartition",
        FeatureCollectionType.GRIB1, dataDir + "GFS_CONUS_80km_#yyyyMMdd_HHmm#.grib1", null, null, null, "file", null);
    result
        .add(new Object[] {dataDir, "GFS_CONUS_80km_20141024_1200.grib1", config, "Relative_humidity_isobaric", 4, 3});

    /*
     * directory partition
     * dataDir = TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/";
     * config = new FeatureCollectionConfig("TestGribCdmIndex", "GFS_CONUS_80km/TestGribCdmIndex",
     * FeatureCollectionType.GRIB1,
     * dataDir + "GFS_CONUS_80km_#yyyyMMdd_HHmm#.grib1", null, null, null, null, null); rm
     * result.add(new Object[]{dataDir, "GFS_CONUS_80km_20120227_0000.grib1", config,
     * "TestGribCdmIndex-CONUS_80km.ncx2", "VAR_7-0-2-52_L100", 10, 9}); //
     */

    // directory partition
    // String dataDir2 = "B:/motherlode/rfc/";
    // FeatureCollectionConfig config2 = new FeatureCollectionConfig("RFC", "grib/NPVU/RFC",
    // FeatureCollectionType.GRIB1,
    // "B:/motherlode/rfc/**/.*grib1$", "yyyyMMdd#.grib1#", null, "directory", null, null);
    // result.add(new Object[]{dataDir2, "kalr/NPVU_RFC_KALR_NWS_152_20141003.grib1", config2, "RFC-rfc.ncx2",
    // "VAR_9-161-128-237_L1_I1_Hour_S4", 336, 310});

    return result;
  }

  @AfterEach
  public void after() {
    // cleanup index files created during test for a given parameter input
    if (config != null) {
      cleanUpIndexFiles(GribCdmIndex.getTopIndexFileFromConfig(config).getPath());
    }
  }

  ///////////////////////////////////////

  String dataDir;
  String newModel;
  FeatureCollectionConfig config;
  String indexFile;
  String varName;
  int orgLen, remLen;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testRemoveFileFromCollectionAlways(String dataDir, String newModel, FeatureCollectionConfig config, String varName,
      int orgLen, int remLen) throws IOException {
    this.dataDir = dataDir;
      this.newModel = newModel;
      this.config = config;
      this.varName = varName;
      this.orgLen = orgLen;
      this.remLen = remLen;
      GribCdmIndex.updateGribCollection(config, CollectionUpdateType.always, logger);
      this.indexFile = GribCdmIndex.getTopIndexFileFromConfig(config).getPath();
    testRemoveFileFromCollection(CollectionUpdateType.always, orgLen, remLen);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testRemoveFileFromCollectionTest(String dataDir, String newModel, FeatureCollectionConfig config, String varName,
      int orgLen, int remLen) throws IOException {
    this.dataDir = dataDir;
      this.newModel = newModel;
      this.config = config;
      this.varName = varName;
      this.orgLen = orgLen;
      this.remLen = remLen;
      GribCdmIndex.updateGribCollection(config, CollectionUpdateType.always, logger);
      this.indexFile = GribCdmIndex.getTopIndexFileFromConfig(config).getPath();
    testRemoveFileFromCollection(CollectionUpdateType.test, orgLen, remLen);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testRemoveFileFromCollectionTestOnly(String dataDir, String newModel, FeatureCollectionConfig config, String varName,
      int orgLen, int remLen) throws IOException {
    this.dataDir = dataDir;
      this.newModel = newModel;
      this.config = config;
      this.varName = varName;
      this.orgLen = orgLen;
      this.remLen = remLen;
      GribCdmIndex.updateGribCollection(config, CollectionUpdateType.always, logger);
      this.indexFile = GribCdmIndex.getTopIndexFileFromConfig(config).getPath();
    testRemoveFileFromCollection(CollectionUpdateType.testIndexOnly, orgLen, orgLen);
  }

  // test when a file gets removed from a collection, ie GribCollectionBuilder
  private void testRemoveFileFromCollection(CollectionUpdateType updateType, int orgLen, int remLen)
      throws IOException {

    System.out.printf("testRemoveFileFromCollection = %s%n", updateType);

    File newModelFile = new File(dataDir + newModel);
    String newModelSave = dataDir + newModel + ".save";
    File newModelFileSave = new File(newModelSave);

    try {
      // remove one of the files from the scan
      if (newModelFile.exists() && !newModelFileSave.exists()) {
        boolean ok = newModelFile.renameTo(newModelFileSave);
        if (!ok)
          throw new IOException("cant rename file " + newModelFile);
      } else if (!newModelFile.exists() && newModelFileSave.exists()) {
        System.out.println("already renamed");
      } else if (!newModelFile.exists() && !newModelFileSave.exists()) {
        throw new IOException("missing " + newModelFile.getPath());
      } else if (newModelFile.exists() && newModelFileSave.exists()) {
        boolean ok = newModelFile.delete();
        if (!ok)
          throw new IOException("cant delete file " + newModelFile.getPath());
      }

      // index this
      boolean changed = GribCdmIndex.updateGribCollection(config, updateType, logger);
      System.out.printf("changed = %s%n", changed);

      // open the resulting index
      try (NetcdfFile ncfile = NetcdfFiles.open(indexFile)) {
        System.out.printf("opened = %s%n", ncfile.getLocation());
        Group g = ncfile.findGroup("TwoD");
        assert g != null;
        Variable v = g.findVariableLocal(varName);
        Assertions.assertNotNull(v, varName);
        Dimension dim0 = v.getDimension(0);
        Assertions.assertEquals(remLen, dim0.getLength(), v.getFullName());
      }

      // new file arrives
      boolean ok = newModelFileSave.renameTo(newModelFile);
      if (!ok)
        throw new IOException("cant rename file");

      // redo the index
      boolean changed2 = GribCdmIndex.updateGribCollection(config, updateType, logger);
      System.out.printf("changed2 = %s%n", changed2);

      // open the resulting index
      try (NetcdfFile ncfile = NetcdfFiles.open(indexFile)) {
        System.out.printf("opened = %s%n", ncfile.getLocation());
        Group g = ncfile.findGroup("TwoD");
        assert g != null;
        Variable v = g.findVariableLocal(varName);
        assert v != null;

        Dimension dim0 = v.getDimension(0);
        assert dim0.getLength() == orgLen : dim0.getLength() + " should be " + orgLen;
      }

    } finally { // leave it it the way we found it
      boolean ok = newModelFileSave.renameTo(newModelFile);
    }
  }

  private static void cleanUpIndexFiles(String indexFile) {
    File indexDir = new File(indexFile).getParentFile();
    Arrays.stream(indexDir.listFiles()).filter(f -> f.getName().endsWith(GribCdmIndex.NCX_SUFFIX))
        .forEach(File::delete);
  }
}
