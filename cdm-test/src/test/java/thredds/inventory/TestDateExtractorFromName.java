/*
 * Copyright (c) 2014-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package thredds.inventory;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.time.CalendarDate;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test DateExtractorFromName
 *
 * @author caron
 * @since 12/8/2014
 */
public class TestDateExtractorFromName {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    // Grib files, one from each model
    result.add(new Object[] {"/san4/work/jcaron/cfsrr/198507", "#cfsrr/#yyyyMM", false, "1985-07-01T00:00:00Z"});
    result.add(new Object[] {"/data/ldm/pub/native/grid/NCEP/GFS/Alaska_191km/20111226/Run_1200.grib1",
        "#Alaska_191km/#yyyyMMdd'/Run_'HHmm", false, "2011-12-26T12:00:00Z"});
    result.add(new Object[] {"/data/ldm/pub/native/grid/NCEP/GFS/Alaska_191km/20111226/Run_1200/stuff/random.grib1",
        "#Alaska_191km/#yyyyMMdd'/Run_'HHmm", false, "2011-12-26T12:00:00Z"});
    result.add(new Object[] {"pgb.ft06.198407", "pgb.ft06.#yyyyMM", true, "1984-07-01T00:00:00Z"});
    result.add(new Object[] {"/random/shit/pgb.ft06.198407", "pgb.ft06.#yyyyMM", true, "1984-07-01T00:00:00Z"});
    result.add(new Object[] {"e20c.oper.an.pl.3hr.128_248_cc.regn80sc.1949120100_1949123121.grb",
        "#regn80sc.#yyyyMMddHH", false, "1949-12-01T00:00:00Z"});
    result.add(new Object[] {"e20c.oper.an.pl.3hr.128_248_cc.regn80sc.1949120100_1949123121.grb",
        "#regn80#'sc.'yyyyMMddHH", false, "1949-12-01T00:00:00Z"});
    result.add(new Object[] {"e20c.oper.an.pl.3hr.128_248_cc.regn80sc.1949120100_1949123121.grb",
        "#regn80#...yyyyMMddHH", false, "1949-12-01T00:00:00Z"});
    result.add(new Object[] {"e20c.oper.an.pl.3hr.128_248_cc.regn80uv.1949120100_1949123121.grb",
        "#regn80#...yyyyMMddHH", false, "1949-12-01T00:00:00Z"});

    return result;
  }

  String name;
  String dateFormatMark;
  boolean useName;
  String result;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void doit(String name, String dateFormatMark, boolean useName, String result) {
    this.name = name;
      this.dateFormatMark = dateFormatMark;
      this.useName = useName;
      this.result = result;
    DateExtractorFromName de = new DateExtractorFromName(dateFormatMark, useName);
    CalendarDate d = de.getCalendarDateFromPath(name);
    logger.debug("{} == {}", name, d);
    assert d.toString().equals(result);
  }
}
