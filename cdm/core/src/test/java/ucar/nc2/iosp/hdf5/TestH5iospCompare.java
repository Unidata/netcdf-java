/* Copyright Unidata */
package ucar.nc2.iosp.hdf5;

import static org.junit.jupiter.api.Assertions.fail;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Formatter;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.Attribute;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.nc2.constants.CDM;
import ucar.nc2.util.CompareNetcdf2;
import ucar.nc2.util.CompareNetcdf2.ObjFilter;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Compare objects in original H5iosp vs H5iospNew using builders. */
@NeedsCdmUnitTest
public class TestH5iospCompare {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static String testDir = TestDir.cdmUnitTestDir + "/formats/hdf5";

  public static Collection<Object[]> getTestParameters() {
    Collection<Object[]> filenames = new ArrayList<>();
    try {
      TestDir.actOnAllParameterized(testDir, new MyFileFilter(), filenames, true);
    } catch (IOException e) {
      filenames.add(new Object[] {e.getMessage()});
    }
    return filenames;
  }

  private String filename;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void compareWithBuilder(String filename) throws IOException {
    this.filename = filename;
    System.out.printf("TestBuilders on %s%n", filename);
    try (NetcdfFile org = NetcdfFile.open(filename)) {
      try (NetcdfFile withBuilder = NetcdfFiles.open(filename)) {
        Formatter f = new Formatter();
        CompareNetcdf2 compare = new CompareNetcdf2(f);
        if (!compare.compare(org, withBuilder, new DimensionsFilter())) {
          System.out.printf("Compare %s%n%s%n", filename, f);
          fail();
        }
      }
    }
  }

  private static class MyFileFilter implements FileFilter {
    @Override
    public boolean accept(File file) {
      if (file.getPath().endsWith(".xml"))
        return false;
      // These are too big, skip
      if (file.getName().endsWith("IASI.h5"))
        return false;
      return true;
    }
  }

  // These files the new iosp does it correctly, so we need to skip comparing dimensions.
  static List<String> skipNames = ImmutableList.of();
  // "PR1B0000-2000101203_010_001.hdf",
  // "MISR_AM1_AGP_P040_F01_24.subset.eos", "MISR_AM1_GRP_TERR_GM_P040_AN.eos",
  // "AMSR_E_L2A_BrightnessTemperatures_V08_200801012345_A.hdf", "AMSR_E_L3_DailyLand_B04_20080101.hdf");

  static class DimensionsFilter implements ObjFilter {
    @Override
    public boolean attCheckOk(Variable v, Attribute att) {
      String name = att.getShortName();

      if (name.equalsIgnoreCase(CDM.ADD_OFFSET))
        return false;
      if (name.equalsIgnoreCase("offset"))
        return false;
      if (name.equalsIgnoreCase(CDM.SCALE_FACTOR))
        return false;
      if (name.equalsIgnoreCase("factor"))
        return false;
      if (name.equalsIgnoreCase("unit"))
        return false;
      if (name.equalsIgnoreCase(CDM.UNITS))
        return false;

      return true;
    }

    @Override
    public boolean varDataTypeCheckOk(Variable v) {
      return true;
    }

    @Override
    public boolean checkDimensionsForFile(String filename) {
      for (String name : skipNames) {
        if (filename.endsWith(name))
          return false;
      }
      return true;
    }
  }
}
