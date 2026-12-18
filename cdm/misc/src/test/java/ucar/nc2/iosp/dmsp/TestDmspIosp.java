/*
 * Copyright (c) 2006-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.dmsp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.IndexIterator;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.*;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class TestDmspIosp {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private String testFilePath = TestDir.cdmUnitTestDir + "formats/dmsp";
  private String testDataFileName = "F14200307192230.n.OIS";

  private String testDataFileFileIdAttValue = "/dmsp/moby-1-3/subscriptions/IBAMA/1353226646955.tmp";
  private String testDataFileDatasetIdAttValue = "DMSP F14 OLS LS & TS";
  private int testDataFileNumBytesPerRecordAttValue = 3040;
  private int testDataFileNumHeaderRecordsAttValue = 1;
  private int testDataFileNumDataRecordsAttValue = 691;
  private int testDataFileNumSamplesPerBandDimAttValue = 1465;
  private String testDataFileSuborbitHistoryAttValue = "F14200307192230.OIS (1,691)";
  private String testDataFileProcessingSystemAttValue = "v2.1b";
  private String testDataFileProcessingDateAttValue = "2003-07-19T19:33:23.000Z";
  // "Sat Jul 19 19:33:23 2003";
  private String testDataFileSpacecraftIdAttValue = "F14";
  private String testDataFileNoradIdAttValue = "24753";
  private double testDataFileAscendingNodeAttValue = 320.55;
  private double testDataFileNodeHeadingAttValue = 8.64;

  private String numDataRecordsDimName = "numScans";
  private String numSamplesPerBandDimName = "numSamplesPerScan";

  private String fileIdAttName = "fileId";
  private String datasetIdAttName = "datasetId";
  private String suborbitHistoryAttName = "suborbitHistory";
  private String processingSystemAttName = "processingSystem";
  private String processingDateAttName = "processingDate";
  private String spacecraftIdAttName = "spacecraftId";
  private String noradIdAttName = "noradId";

  private String ascendingNodeAttName = "ascendingNode";
  private String nodeHeadingAttName = "nodeHeading";

  private DMSPHeader meHeader = null;
  private ucar.unidata.io.RandomAccessFile meRaf = null;
  private NetcdfFile meNcf = null;

  @Test
  public void testDateFormatHandler() {
    String isoDateFormatString = "yyyy-MM-dd";
    String isoTimeFormatString = "HH:mm:ss.SSSz";
    String isoDateTimeFormatString = "yyyy-MM-dd\'T\'HH:mm:ss.SSSz";
    String altDateTimeFormatString = "EEE MMM dd HH:mm:ss yyyy";

    int targetDate1Year = 2003;
    int targetDate1Month = 6; // July
    int targetDate1Day = 19;
    int targetDate1Hour = 19;
    int targetDate1Minute = 33;
    int targetDate1Second = 23;
    int targetDate1Milisecond = 0;

    String targetDate1ISODateString = "2003-07-19";
    String targetDate1ISODateTimeString = "2003-07-19T19:33:23.000GMT";
    String targetDate1AltDateTimeString = "Sat Jul 19 19:33:23 2003";

    Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US);
    calendar.set(targetDate1Year, targetDate1Month, targetDate1Day, targetDate1Hour, targetDate1Minute,
        targetDate1Second);
    calendar.set(Calendar.MILLISECOND, targetDate1Milisecond);
    Date targetDate1 = calendar.getTime();

    Date testDate = null;
    String testDateTimeString = null;


    // Test that alternate date/time format string is as expected.
    assertTrue(DMSPHeader.DateFormatHandler.ALT_DATE_TIME.getDateTimeFormatString().equals(altDateTimeFormatString),
        "Alternate date/time format string <" + DMSPHeader.DateFormatHandler.ALT_DATE_TIME.getDateTimeFormatString()
            + "> not as expected <" + altDateTimeFormatString + ">.");

    // Test that alternate date/time format string handler parses date/time string properly.
    try {
      testDate = DMSPHeader.DateFormatHandler.ALT_DATE_TIME.getDateFromDateTimeString(targetDate1AltDateTimeString);
    } catch (ParseException e) {
      assertTrue(false, "Unexpected ParseException while parsing date/time string <" + targetDate1AltDateTimeString
          + ">: " + e.getMessage());
    }
    assertTrue(testDate.equals(targetDate1),
        "Alternate date/time <" + testDate + "> not as expected <" + targetDate1.toString() + ">.");

    // Test that alternate date/time format string handler formats date/time properly.
    testDateTimeString = DMSPHeader.DateFormatHandler.ALT_DATE_TIME.getDateTimeStringFromDate(targetDate1);
    assertTrue(testDateTimeString.equals(targetDate1AltDateTimeString),
        "Date/time string <" + testDateTimeString + "> not as expected <" + targetDate1AltDateTimeString + ">.");
  }

  /**
   * Test ...
   */
  @Test
  @NeedsCdmUnitTest
  public void testDimAndAtt() throws IOException {
    setupReadDmspAsNetcdf(this.testFilePath, this.testDataFileName);
    assertTrue(meNcf != null, "Created NetcdfFile is null.");

    // // Test some header information not available from NetcdfFile.
    // assertTrue(// meHeader.getRecordSizeInBytes() == this.testDataFileNumBytesPerRecordAttValue, "Number of bytes per
    // records <" + meHeader.getRecordSizeInBytes() + "> not as expected <" +
    // this.testDataFileNumBytesPerRecordAttValue + ">.");
    // assertTrue(// meHeader.getNumHeaderRecords() == this.testDataFileNumHeaderRecordsAttValue, "Number of header
    // records <" + meHeader.getNumHeaderRecords() + "> not as expected <" +
    // this.testDataFileNumHeaderRecordsAttValue + ">.");


    // Test for the dimensions of the NetcdfFile.
    Dimension curDim = meNcf.getRootGroup().findDimension(this.numDataRecordsDimName);
    assertTrue(curDim.getLength() == this.testDataFileNumDataRecordsAttValue, "Number of data records <"
        + curDim.getLength() + "> not as expected <" + this.testDataFileNumDataRecordsAttValue + ">.");

    curDim = meNcf.getRootGroup().findDimension(this.numSamplesPerBandDimName);
    assertTrue(curDim.getLength() == this.testDataFileNumSamplesPerBandDimAttValue, "Number of bytes per records <"
        + curDim.getLength() + "> not as expected <" + this.testDataFileNumSamplesPerBandDimAttValue + ">.");

    // Test for the attributes of the NetcdfFile.
    Attribute curAtt = meNcf.getRootGroup().findAttribute(this.fileIdAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileFileIdAttValue), "FileId attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileFileIdAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.datasetIdAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileDatasetIdAttValue), "DatasetId attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileDatasetIdAttValue + ">.");


    curAtt = meNcf.getRootGroup().findAttribute(this.suborbitHistoryAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileSuborbitHistoryAttValue), "SuborbitHistory attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileSuborbitHistoryAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.processingSystemAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileProcessingSystemAttValue), "ProcessingSystem attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileProcessingSystemAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.processingDateAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileProcessingDateAttValue), "ProcessingDate attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileProcessingDateAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.spacecraftIdAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileSpacecraftIdAttValue), "SpacecraftId attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileSpacecraftIdAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.noradIdAttName);
    assertTrue(curAtt.getStringValue().equals(this.testDataFileNoradIdAttValue), "ProcessingDate attribute <"
        + curAtt.getStringValue() + "> not as expected <" + this.testDataFileNoradIdAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.ascendingNodeAttName);
    assertTrue(curAtt.getNumericValue().doubleValue() == testDataFileAscendingNodeAttValue,
        "AscendingNode attribute <" + curAtt.getNumericValue().doubleValue() + "> not as expected <"
            + this.testDataFileAscendingNodeAttValue + ">.");

    curAtt = meNcf.getRootGroup().findAttribute(this.nodeHeadingAttName);
    assertTrue(curAtt.getNumericValue().doubleValue() == testDataFileNodeHeadingAttValue, "NodeHeading attribute <"
        + curAtt.getNumericValue().doubleValue() + "> not as expected <" + this.testDataFileNodeHeadingAttValue + ">.");

    meNcf.close();

  }

  @Test
  @NeedsCdmUnitTest
  public void testReadEpoch() throws IOException {
    setupReadDmspAsNetcdf(this.testFilePath, this.testDataFileName);

    // Test reading year.
    ucar.ma2.Array year = null;
    try {
      year = meNcf.findVariable("year").read();
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"year\" variable: " + e.getMessage());
    }
    int val = 0;
    IndexIterator iter = year.getIndexIterator();
    while (iter.hasNext()) {
      val = iter.getIntNext();
      assertTrue(val == 2003, "Value of variable \"year\" <" + val + "> not expected <2003>.");
    }

    // Test reading dayOfYear.
    ucar.ma2.Array dayOfYear = null;
    try {
      dayOfYear = meNcf.findVariable("dayOfYear").read();
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"dayOfYear\" variable: " + e.getMessage());
    }
    val = 0;
    iter = dayOfYear.getIndexIterator();
    while (iter.hasNext()) {
      val = iter.getIntNext();
      assertTrue(val == 200, "Value of variable \"dayOfYear\" <" + val + "> not expected <200>.");
    }

    // Test reading dayOfYear.
    ucar.ma2.Array secondsOfDay = null;
    try {
      secondsOfDay = meNcf.findVariable("secondsOfDay").read();
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"secondsOfDay\" variable: " + e.getMessage());
    }
    double prevVal = 0;
    double curVal = 0;
    double timeInterval = 0;
    double timeIntervalGuess = 0.42;
    double delta = 0.01;

    iter = secondsOfDay.getIndexIterator();
    if (iter.hasNext()) {
      prevVal = iter.getDoubleNext();
      int timeStep = 1;
      while (iter.hasNext()) {
        curVal = iter.getDoubleNext();
        timeInterval = curVal - prevVal;
        StringBuffer tmpMsg = new StringBuffer("Variable \"secondsOfDay\": [").append(timeStep).append("]=<")
            .append(curVal).append(">, [").append((timeStep - 1)).append("]=<").append(prevVal).append("> difference <")
            .append(timeInterval).append("> not within delta <").append(delta).append("> of expected <")
            .append(timeIntervalGuess).append(">.");
        assertTrue(timeInterval >= timeIntervalGuess - delta && timeInterval <= timeIntervalGuess + delta,
            tmpMsg.toString());
        prevVal = curVal;
        timeStep++;
      }
    }

    meNcf.close();
  }

  @Test
  @NeedsCdmUnitTest
  public void testLatLonCalcAndCache() throws IOException {
    setupReadDmspAsNetcdf(this.testFilePath, this.testDataFileName);

    Variable latVar = meNcf.findVariable("latitude");

    ucar.ma2.Array latitude = null;
    try {
      latitude = latVar.read();
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"latitude\" variable: " + e.getMessage());
    }

    // Test that difference between neighboring pixels in first scan is small
    IndexIterator iter = latitude.getIndexIterator();
    float curVal = 0.0F;
    float diff = 0.0F;
    float biggestDiff = 0.0F;
    float smallestDiff = 0.0F;
    float prevVal = iter.getFloatNext();
    int cnt = 1;
    while (iter.hasNext() && cnt < 1465) {
      curVal = iter.getFloatNext();
      diff = curVal - prevVal;
      if (cnt == 1) {
        biggestDiff = diff;
        smallestDiff = diff;
      } else {
        if (diff > biggestDiff)
          biggestDiff = diff;
        if (diff < smallestDiff)
          smallestDiff = diff;
      }
      // System.out.println( curVal + " : " + diff);
      prevVal = curVal;
      cnt++;
    }
    // System.out.println( "\nBiggest Diff=" + biggestDiff);
    // System.out.println( "Smallest Diff=" + smallestDiff);
    assertTrue(biggestDiff < 0.004, "Biggest difference in latitude between neighboring pixels of the first scan <"
        + biggestDiff + "> bigger than expected <0.004>.");
    assertTrue(smallestDiff > 0.002, "Smallest difference in latitude between neighboring pixels of the first scan <"
        + smallestDiff + "> smaller than expected <0.002>.");

    // Now test that the user isn't getting the cached data.
    float lat1 = latitude.getFloat(latitude.getIndex().set(0, 0));
    latitude.setFloat(latitude.getIndex().set(0, 0), lat1 + 100.0F);

    ucar.ma2.Array latPointAfterModify = null;

    try {
      latPointAfterModify = latVar.read("0:0:1,0:0:1");
    } catch (InvalidRangeException e) {
      assertTrue(false, "Unexpected InvalidRangeException reading \"latitude\" variable: " + e.getMessage());
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"latitude\" variable: " + e.getMessage());
    }

    float lat1After = latPointAfterModify.getFloat(latPointAfterModify.getIndex().set(0, 0));
    assertTrue(lat1 == lat1After, "Value of lat[0,0] <" + lat1 + "> changed <" + lat1After + ">");

    meNcf.close();
  }

  // From: John Caron
  // Date: 9 May 2006
  // I just tracked down an insidious bug where Array.section() was used
  // instead of Array.sectionNoReduce(). The difference is that section()
  // will eliminate any dimension of length =1, thus reducing the rank.
  //
  // I.e., if a user requests one point in a particular dimension, that
  // dimension will be removed.
  @Test
  @NeedsCdmUnitTest
  public void testSectionVsSectionNoReduce() throws IOException {
    setupReadDmspAsNetcdf(this.testFilePath, this.testDataFileName);

    Variable yearVar = meNcf.findVariable("year");
    assertTrue(yearVar.getRank() == 1, "Year variable not of rank one.");

    Variable visVar = meNcf.findVariable("visibleImagery");
    assertTrue(visVar.getRank() == 2, "Visible imagery variable not of rank two.");

    Variable irVar = meNcf.findVariable("infraredImagery");
    assertTrue(irVar.getRank() == 2, "Infrared imagery variable not of rank two.");

    long visSize = visVar.getSize();
    long irSize = irVar.getSize();
    assertTrue(visSize == irSize,
        "Visible and infrared imagery variables are different sizes (" + visSize + " vs " + irSize + ".");

    // Read in year variable with section not for single point.
    ucar.ma2.Array yearArray = null;
    try {
      yearArray = yearVar.read("0:1:1");
    } catch (InvalidRangeException e) {
      assertTrue(false, "Unexpected InvalidRangeException reading \"year\" variable: " + e.getMessage());
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"year\" variable: " + e.getMessage());
    }

    int yearRank = yearArray.getRank();
    assertTrue(yearRank == 1, "Year array not rank 1 <" + yearRank + ">");

    // Read in visible imagery with only one point selected in one dimension.
    ucar.ma2.Array visArray = null;
    try {
      visArray = visVar.read("0:0:1,0:1:1");
    } catch (InvalidRangeException e) {
      assertTrue(false, "Unexpected InvalidRangeException reading \"visibleImagery\" variable: " + e.getMessage());
    } catch (IOException e) {
      assertTrue(false, "Unexpected IOException reading \"visibleImagery\" variable: " + e.getMessage());
    }

    int visRank = visArray.getRank();
    assertTrue(visRank == 2, "Latitude array rank not 2 <" + visRank + ">.");


    meNcf.close();
  }

  private void setupReadDmspAsNetcdf(String testFilePath, String testDataFileName) {
    // Register the DMSP IOServiceProvider.
    try {
      NetcdfFile.registerIOProvider(DMSPiosp.class);
    } catch (IllegalAccessException e) {
      assertTrue(false, "Unexpected IllegalAccessException registering DMSPiosp: " + e.getMessage());
    } catch (InstantiationException e) {
      assertTrue(false, "Unexpected InstantiationException registering DMSPiosp: " + e.getMessage());
    }

    // Make sure test DMSP file exists and such.
    File testFile = new File(testFilePath, testDataFileName);
    assertTrue(testFile.exists(), "Test file <" + testFile.getAbsolutePath() + "> does not exist.");
    assertTrue(testFile.canRead(), "Test file <" + testFile.getAbsolutePath() + "> cannot be read.");
    assertTrue(!testFile.isDirectory(), "Test file <" + testFile.getAbsolutePath() + "> is a directory.");

    // Open test DMSP file as NetCDF file.
    try {
      meNcf = NetcdfFiles.open(testFilePath + "/" + testDataFileName);
    } catch (IOException e) {
      assertTrue(false,
          "Unexpected IOException opening DMSP file <" + testFile.getAbsolutePath() + ">: " + e.getMessage());
    }
  }

}

/*
 * $Log: TestDmspIosp.java,v $
 * Revision 1.5 2006/05/31 19:04:41 edavis
 * Fix bug with use of section() instead of sectionNoReduce().
 * Also, fix so that copy of cached data is returned to user instead of backing store.
 *
 * Revision 1.4 2005/07/25 00:07:13 caron
 * cache debugging
 *
 * Revision 1.3 2004/10/14 00:13:01 edavis
 * Comment out some print statements.
 *
 * Revision 1.2 2004/10/13 15:30:35 edavis
 * Some clean up and add test for latitude/longitude calculation.
 *
 * Revision 1.1 2004/10/06 21:47:06 edavis
 * Initial tests for ucar.nc2.iosp.dmsp classes.
 *
 */
