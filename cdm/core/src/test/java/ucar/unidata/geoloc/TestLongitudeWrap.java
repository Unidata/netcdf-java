/* Copyright Unidata */
package ucar.unidata.geoloc;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.unidata.util.test.Assert2;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Describe
 *
 * @author caron
 * @since 9/11/2015.
 */
public class TestLongitudeWrap {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {100, -100, 200});

    return result;
  }

  double lat1, lat2, expected;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void doit(double lat1, double lat2, double expected) {
    this.lat1 = lat1;
      this.lat2 = lat2;
      this.expected = expected;
    double compute = lonDiff(lat1, lat2);
    logger.debug("({} - {}) = {}, expect {}", lat1, lat2, compute, expected);
    Assert2.assertNearlyEquals(expected, compute);
    Assertions.assertTrue(Math.abs(compute) < 360.0);
  }

  /**
   * Starting from lon1, find
   * Find difference (lon1 - lon2) normalized so that maximum value is += 180.
   *
   * @param lon1 start
   * @param lon2 end
   * @return
   */
  public static double lonDiff(double lon1, double lon2) {
    return Math.IEEEremainder(lon1 - lon2, 720.0);
  }
}
