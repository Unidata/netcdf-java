/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.grib.grib1.tables;

import ucar.nc2.grib.GribStatType;
import ucar.nc2.grib.GribUtils;
import ucar.nc2.grib.grib1.Grib1ParamTime;
import ucar.nc2.grib.grib1.Grib1SectionProductDefinition;
import ucar.nc2.time.CalendarPeriod;

/** ECMWF overrides of GRIB1 code table 5. */
class EcmwfTables extends Grib1Customizer {
  private static final CalendarPeriod DAY = CalendarPeriod.of(1, CalendarPeriod.Field.Day);

  EcmwfTables(Grib1ParamTables tables) {
    super(98, tables);
  }

  @Override
  public Grib1ParamTime getParamTime(Grib1SectionProductDefinition pds) {
    int indicator = pds.getTimeRangeIndicator();
    if (indicator != 128 && indicator != 130) {
      return super.getParamTime(pds);
    }

    int start = pds.getTimeValue1();
    int end = pds.getTimeValue2();
    int forecasts = pds.getNincluded();
    if (forecasts < 1 || end < start) {
      throw new IllegalArgumentException("Invalid ECMWF GRIB1 forecast average for indicator " + indicator);
    }
    if (forecasts > 1) {
      int referenceInterval = end - start;
      if (indicator == 128) {
        CalendarPeriod unit = GribUtils.getCalendarPeriod(convertTimeUnit(pds.getTimeUnit()));
        if (unit.getField() == CalendarPeriod.Field.Month || unit.getField() == CalendarPeriod.Field.Year) {
          throw new IllegalArgumentException("ECMWF GRIB1 indicator 128 requires a fixed-duration time unit");
        }
        referenceInterval = (int) unit.getConvertFactor(DAY);
      }
      end += (forecasts - 1) * referenceInterval;
    }
    return new Grib1ParamTime(this, indicator, true, start, end, 0);
  }

  @Override
  public GribStatType getStatType(int timeRangeIndicator) {
    return timeRangeIndicator == 128 || timeRangeIndicator == 130 ? GribStatType.Average
        : super.getStatType(timeRangeIndicator);
  }

  @Override
  public String getTimeTypeName(int timeRangeIndicator) {
    switch (timeRangeIndicator) {
      case 128:
        return "Average of forecasts with reference times 24 hours apart";
      case 130:
        return "Average of forecasts with consecutive valid time intervals";
      default:
        return super.getTimeTypeName(timeRangeIndicator);
    }
  }
}
