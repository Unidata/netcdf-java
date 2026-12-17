/* Copyright Unidata */
package ucar.nc2.grib;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import thredds.inventory.CollectionUpdateType;
import ucar.nc2.grib.grib1.Grib1Index;
import ucar.nc2.grib.grib2.Grib2Index;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test can read both proto2 and proto3 gbx9.
 * Also test failure mode for invalid proto.
 *
 * @author caron
 * @since 11/28/2015.
 */
public class TestGribIndexProto {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();
    result.add(new Object[] {"grib1.proto2.gbx9", true, true});
    result.add(new Object[] {"grib1.proto3.gbx9", true, false});
    result.add(new Object[] {"grib1.proto3.syntax2.gbx9", true, true});
    result.add(new Object[] {"grib2.proto2.gbx9", false, true});
    result.add(new Object[] {"grib2.proto3.gbx9", false, false});
    result.add(new Object[] {"grib2.proto3.syntax2.gbx9", false, true});
    return result;
  }

  String filename;
  boolean isGrib1;
  boolean expectedResult;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testOpen(String ds, boolean isGrib1, boolean expectedResult) {
    this.filename = "../grib/src/test/data/index/" + ds;
      this.isGrib1 = isGrib1;
      this.expectedResult = expectedResult;
    try {
      if (isGrib1) {
        Grib1Index reader = new Grib1Index();
        boolean result = reader.readIndex(filename, -1, CollectionUpdateType.never);
        assertEquals(expectedResult, result);
      } else {
        Grib2Index reader = new Grib2Index();
        boolean result = reader.readIndex(filename, -1, CollectionUpdateType.never);
        assertEquals(expectedResult, result);
      }
    } catch (Exception e) {
      fail("Exception should not be thrown");
    }
  }
}

