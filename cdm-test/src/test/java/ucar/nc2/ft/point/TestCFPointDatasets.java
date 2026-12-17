/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft.point;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.nc2.write.NetcdfCopier;
import ucar.nc2.write.NetcdfFormatWriter;
import ucar.unidata.util.test.CheckPointFeatureDataset;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Synthetic (Ncml) datasets for testing point feature variants.
 * not dependent on cdmUnitTest, so can be run with travis.
 *
 * @author caron
 * @since 6/27/2014
 */
public class TestCFPointDatasets {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  public static String CFpointObs_topdir = TestDir.cdmLocalFromTestDataDir + "point/";

  public static List<Object[]> getPointDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "point.ncml", FeatureType.POINT, 3});
    result.add(new Object[] {CFpointObs_topdir + "pointUnlimited.nc", FeatureType.POINT, 3});
    result.add(new Object[] {CFpointObs_topdir + "pointMissing.ncml", FeatureType.POINT, 4});
    return result;
  }


  public static List<Object[]> getStationDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "stationSingle.ncml", FeatureType.STATION, 3});
    result.add(new Object[] {CFpointObs_topdir + "stationSingleWithZlevel.ncml", FeatureType.STATION, 3});
    result.add(new Object[] {CFpointObs_topdir + "stationMultidim.ncml", FeatureType.STATION, 15});
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimTimeJoin.ncml", FeatureType.STATION, 15});
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimUnlimited.nc", FeatureType.STATION, 15}); // */
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimUnlimited.ncml", FeatureType.STATION, 15}); // */
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimMissingTime.ncml", FeatureType.STATION, 12});
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimMissingId.ncml", FeatureType.STATION, 9}); // */
    result.add(new Object[] {CFpointObs_topdir + "stationMultidimMissingIdString.ncml", FeatureType.STATION, 12});
    result.add(new Object[] {CFpointObs_topdir + "stationRaggedContig.ncml", FeatureType.STATION, 6});
    result.add(new Object[] {CFpointObs_topdir + "stationRaggedIndex.ncml", FeatureType.STATION, 6});
    result.add(new Object[] {CFpointObs_topdir + "stationRaggedMissing.ncml", FeatureType.STATION, 5});
    result.add(new Object[] {CFpointObs_topdir + "stationData2Levels.ncml", FeatureType.STATION, 15});
    return result;
  }

  public static List<Object[]> getProfileDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "profileSingle.ncml", FeatureType.PROFILE, 13});
    result.add(new Object[] {CFpointObs_topdir + "profileSingleTimePrecise.ncml", FeatureType.PROFILE, 12});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidim.ncml", FeatureType.PROFILE, 50});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidimTimePrecise.ncml", FeatureType.PROFILE, 50});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidimZJoin.ncml", FeatureType.PROFILE, 50});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidimZJoinTimePrecise.ncml", FeatureType.PROFILE, 50});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidimMissingId.ncml", FeatureType.PROFILE, 40});
    result.add(new Object[] {CFpointObs_topdir + "profileMultidimMissingAlt.ncml", FeatureType.PROFILE, 14});
    result.add(new Object[] {CFpointObs_topdir + "profileRaggedContig.ncml", FeatureType.PROFILE, 6});
    result.add(new Object[] {CFpointObs_topdir + "profileRaggedContigTimePrecise.ncml", FeatureType.PROFILE, 6});
    result.add(new Object[] {CFpointObs_topdir + "profileRaggedIndex.ncml", FeatureType.PROFILE, 22});
    result.add(new Object[] {CFpointObs_topdir + "profileRaggedIndexTimePrecise.ncml", FeatureType.PROFILE, 22});
    result.add(new Object[] {CFpointObs_topdir + "profileData2Levels.ncml", FeatureType.PROFILE, 50});
    return result;
  }

  public static List<Object[]> getTrajectoryDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "trajSingle.ncml", FeatureType.TRAJECTORY, 10});
    result.add(new Object[] {CFpointObs_topdir + "trajMultidim.ncml", FeatureType.TRAJECTORY, 20});
    result.add(new Object[] {CFpointObs_topdir + "trajMultidimMissingId.ncml", FeatureType.TRAJECTORY, 30});
    result.add(new Object[] {CFpointObs_topdir + "trajMultidimMissingTime.ncml", FeatureType.TRAJECTORY, 18});
    result.add(new Object[] {CFpointObs_topdir + "trajRaggedContig.ncml", FeatureType.TRAJECTORY, 6});
    result.add(new Object[] {CFpointObs_topdir + "trajRaggedIndex.ncml", FeatureType.TRAJECTORY, 6});
    result.add(new Object[] {CFpointObs_topdir + "trajRaggedMissing.ncml", FeatureType.TRAJECTORY, 5});
    return result;
  }

  public static List<Object[]> getStationProfileDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "stationProfileSingle.ncml", FeatureType.STATION_PROFILE, 9});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileSingleTimeJoin.ncml", FeatureType.STATION_PROFILE, 9});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileMultidim.ncml", FeatureType.STATION_PROFILE, 18});
    result
        .add(new Object[] {CFpointObs_topdir + "stationProfileMultidimUnlimited.nc", FeatureType.STATION_PROFILE, 18});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileMultidimJoinZ.ncml", FeatureType.STATION_PROFILE, 24});
    result
        .add(new Object[] {CFpointObs_topdir + "stationProfileMultidimJoinTime.ncml", FeatureType.STATION_PROFILE, 18});
    result.add(
        new Object[] {CFpointObs_topdir + "stationProfileMultidimJoinTimeAndZ.ncml", FeatureType.STATION_PROFILE, 36});
    result.add(
        new Object[] {CFpointObs_topdir + "stationProfileMultidimMissingId.ncml", FeatureType.STATION_PROFILE, 27});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileMultidimMissingIdString.ncml",
        FeatureType.STATION_PROFILE, 27});
    result.add(
        new Object[] {CFpointObs_topdir + "stationProfileMultidimMissingTime.ncml", FeatureType.STATION_PROFILE, 16});
    result.add(
        new Object[] {CFpointObs_topdir + "stationProfileMultidimMissingAlt.ncml", FeatureType.STATION_PROFILE, 15});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileRagged.ncml", FeatureType.STATION_PROFILE, 14});
    result.add(new Object[] {CFpointObs_topdir + "stationProfileRaggedJoinTime.ncml", FeatureType.STATION_PROFILE, 14});
    return result;
  }

  public static List<Object[]> getSectionDatasets() {
    List<Object[]> result = new ArrayList<>();

    result.add(new Object[] {CFpointObs_topdir + "sectionSingle.ncml", FeatureType.TRAJECTORY_PROFILE, 50});
    result.add(new Object[] {CFpointObs_topdir + "sectionMultidim.ncml", FeatureType.TRAJECTORY_PROFILE, 100});
    result.add(new Object[] {CFpointObs_topdir + "sectionMultidimJoinZ.ncml", FeatureType.TRAJECTORY_PROFILE, 100});
    result.add(new Object[] {CFpointObs_topdir + "sectionMultidimMissingId.ncml", FeatureType.TRAJECTORY_PROFILE, 100});
    result.add(
        new Object[] {CFpointObs_topdir + "sectionMultidimMissingIdString.ncml", FeatureType.TRAJECTORY_PROFILE, 100});
    result
        .add(new Object[] {CFpointObs_topdir + "sectionMultidimMissingTime.ncml", FeatureType.TRAJECTORY_PROFILE, 28});
    result.add(new Object[] {CFpointObs_topdir + "sectionMultidimMissingAlt.ncml", FeatureType.TRAJECTORY_PROFILE, 18});
    result.add(new Object[] {CFpointObs_topdir + "sectionRagged.ncml", FeatureType.TRAJECTORY_PROFILE, 12});
    return result;
  }

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    result.addAll(TestCFPointDatasets.getPointDatasets());
    result.addAll(TestCFPointDatasets.getStationDatasets());
    result.addAll(TestCFPointDatasets.getProfileDatasets());
    result.addAll(TestCFPointDatasets.getTrajectoryDatasets());
    result.addAll(TestCFPointDatasets.getStationProfileDatasets());
    result.addAll(TestCFPointDatasets.getSectionDatasets());

    return result;
  }

  private String location;
  private FeatureType ftype;
  private int countExpected;
  private boolean show = false;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void checkPointDataset(String location, FeatureType ftype, int countExpected) throws IOException {
    this.location = location;
      this.ftype = ftype;
      this.countExpected = countExpected;
    CheckPointFeatureDataset checker = new CheckPointFeatureDataset(location, ftype, show);
    Assertions.assertEquals(countExpected, checker.check(), "npoints");
  }

  // Convert all NCML files in CFpointObs_topdir to NetCDF-3 files.
  public static void main(String[] args) throws IOException {
    File examplesDir = new File("cdm/core/src/test/data/point/");
    File convertedDir = new File(examplesDir, "converted");
    convertedDir.mkdirs();

    for (File inputFile : examplesDir.listFiles(new NcmlFilenameFilter())) {
      String inputFilePath = inputFile.getCanonicalPath();
      String outputFileName = inputFile.getName().substring(0, inputFile.getName().length() - 2);
      String outputFilePath = new File(convertedDir, outputFileName).getCanonicalPath();
      System.out.printf("Writing %s to %s.%n", inputFilePath, outputFilePath);

      try (NetcdfFile ncfileIn = NetcdfDatasets.openFile(inputFilePath, null)) {
        NetcdfFormatWriter.Builder builder = NetcdfFormatWriter.createNewNetcdf3(outputFilePath);
        NetcdfCopier copier = NetcdfCopier.create(ncfileIn, builder);
        try (NetcdfFile ncout2 = copier.write(null)) {
          // empty
        }
      }
    }
  }

  private static class NcmlFilenameFilter implements FilenameFilter {
    @Override
    public boolean accept(File dir, String name) {
      return name.endsWith("ncml");
    }
  }
}
