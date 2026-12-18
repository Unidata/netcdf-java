/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package thredds.featurecollection;

import org.jdom2.Document;
import org.jdom2.JDOMException;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.ft.FeatureDatasetFactoryManager;
import ucar.nc2.ft.FeatureDatasetPoint;
import ucar.nc2.ft.point.writer.FeatureDatasetCapabilitiesWriter;
import ucar.nc2.time.CalendarDateRange;
import ucar.nc2.time.CalendarDateUnit;
import ucar.unidata.geoloc.LatLonRect;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test FeatureDatasetCapabilitiesXML
 *
 * @author caron
 * @since 9/23/2015
 */
@NeedsCdmUnitTest
public class TestFeatureDatasetCapabilitiesXML {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/point/ship/nc/Surface_Buoy_20090920_0000.nc",
        "http://thredds.ucar.edu/thredds/cdmremote/idd/buoy/collection", false});

    return result;
  }

  String location;
  String path;
  boolean hasAlt;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void doOne(String location, String path, boolean hasAlt) throws IOException, JDOMException {
    this.location = location;
      this.path = path;
      this.hasAlt = hasAlt;
    FeatureDatasetCapabilitiesWriter capWriter;

    try (Formatter formatter = new Formatter()) {
      FeatureDatasetPoint fdp =
          (FeatureDatasetPoint) FeatureDatasetFactoryManager.open(FeatureType.ANY_POINT, location, null, formatter);
      // Calculates lat/lon bounding box and date range. If we skip this step, FeatureDatasetCapabilitiesWriter
      // will not include "TimeSpan" and "LatLonBox" in the document.
      fdp.calcBounds(formatter);

      logger.debug(formatter.toString());
      capWriter = new FeatureDatasetCapabilitiesWriter(fdp, path);
    }

    File f = File.createTempFile("temp", null, tempFolder);
    try (FileOutputStream fos = new FileOutputStream(f)) {
      capWriter.getCapabilities(fos);
    }
    logger.debug("{} written", f.getPath());

    // round trip
    Document doc = capWriter.readCapabilitiesDocument(new FileInputStream(f));
    XMLOutputter fmt = new XMLOutputter(Format.getPrettyFormat());
    String xml = fmt.outputString(doc);
    logger.debug(xml);

    String altUnits = FeatureDatasetCapabilitiesWriter.getAltUnits(doc);
    if (hasAlt)
      logger.debug("altUnits={}", altUnits);
    Assertions.assertEquals(hasAlt, altUnits != null);

    CalendarDateUnit cdu = FeatureDatasetCapabilitiesWriter.getTimeUnit(doc);
    Assertions.assertNotNull(cdu, "cdu");
    logger.debug("CalendarDateUnit= {}", cdu);
    logger.debug("Calendar= {}", cdu.getCalendar());

    CalendarDateRange cd = FeatureDatasetCapabilitiesWriter.getTimeSpan(doc); // Looks for "TimeSpan" in doc.
    Assertions.assertNotNull(cd, "CalendarDateRange");
    logger.debug("CalendarDateRange= {}", cd);

    LatLonRect bbox = FeatureDatasetCapabilitiesWriter.getSpatialExtent(doc); // Looks for "LatLonBox" in doc.
    Assertions.assertNotNull(bbox, "bbox");
    logger.debug("LatLonRect= {}", bbox);
  }
}
