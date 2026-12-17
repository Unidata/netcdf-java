/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.point;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.constants.FeatureType;
import ucar.unidata.util.test.CheckPointFeatureDataset;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Synthetic (Ncml) datasets for testing point feature variants
 *
 * @author caron
 * @since 6/27/2014
 */
public class TestPreCFpointDatasets {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  public static String CFpointObs_pre16 = TestDir.cdmLocalFromTestDataDir + "pointPre1.6/";

  public static List<Object[]> getTestParameters() {
    return TestPointDatasets.getAllFilesInDirectory(CFpointObs_pre16, new FileFilter() {
      public boolean accept(File f) {
        return !f.getPath().contains("Flat");
      }
    });
  }

  String location;
  FeatureType ftype;
  boolean show = false;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void checkPointDataset(String location, FeatureType ftype) throws IOException {
    this.location = location;
      this.ftype = ftype;
    CheckPointFeatureDataset checker = new CheckPointFeatureDataset(location, ftype, show);
    Assertions.assertTrue(0 < checker.check(), "npoints");
  }

}
