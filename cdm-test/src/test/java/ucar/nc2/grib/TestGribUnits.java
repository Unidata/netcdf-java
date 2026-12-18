/*
 * Copyright (c) 2016-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.Attribute;
import ucar.nc2.Group;
import ucar.nc2.Variable;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.lang.invoke.MethodHandles;

/**
 * Created by rmay on 3/2/16.
 */
@NeedsCdmUnitTest
public class TestGribUnits {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void test_ordered_sequence_units() throws IOException {
    // Make sure we return the udunits string of "count"
    String filename = "tds/ncep/WW3_Coastal_Alaska_20140804_0000.grib2";
    try (NetcdfDataset ds = NetcdfDatasets.openDataset(TestDir.cdmUnitTestDir + filename)) {
      Variable var = ds.getRootGroup().findVariableLocal("ordered_sequence_of_data");
      Attribute att = var.findAttribute("units");
      Assertions.assertNotNull(att);
      Assertions.assertEquals("count", att.getStringValue());
    }
  }

  @Test
  public void test_true_degrees() throws IOException {
    // Make sure we return grib units of "degree true" as "degree_true"
    String filename = "tds/ncep/NDFD_CONUS_5km_20140805_1200.grib2";
    try (NetcdfDataset ds = NetcdfDatasets.openDataset(TestDir.cdmUnitTestDir + filename)) {
      Group grp = ds.getRootGroup();
      Assertions.assertNotNull(grp);

      Variable var = grp.findVariableLocal("Wind_direction_from_which_blowing_height_above_ground");
      Assertions.assertNotNull(var);

      Attribute att = var.findAttribute("units");
      Assertions.assertNotNull(att);
      Assertions.assertEquals("degree_true", att.getStringValue());
    }
  }

  @Test
  public void test_code_table() throws IOException {
    // Make sure we don't add '.' to "Code table a.b.c"
    String filename = "tds/ncep/NDFD_CONUS_5km_20140805_1200.grib2";
    try (NetcdfDataset ds = NetcdfDatasets.openDataset(TestDir.cdmUnitTestDir + filename)) {
      Group grp = ds.getRootGroup();
      Assertions.assertNotNull(grp);

      Variable var = grp.findVariableLocal("Categorical_Rain_surface");
      Assertions.assertNotNull(var);

      Attribute att = var.findAttribute("units");
      Assertions.assertNotNull(att);
      Assertions.assertEquals("Code table 4.222", att.getStringValue());
    }
  }
}
