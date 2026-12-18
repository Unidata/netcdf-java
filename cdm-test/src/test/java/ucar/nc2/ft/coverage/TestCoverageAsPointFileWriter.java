/* Copyright */
package ucar.nc2.ft.coverage;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.constants.FeatureType;
import ucar.nc2.dt.grid.GridDataset;
import ucar.nc2.ft.*;
import ucar.nc2.ft.point.writer2.CFPointWriter;
import ucar.nc2.ft2.coverage.FeatureDatasetCoverage;
import ucar.nc2.ft2.coverage.CoverageCollection;
import ucar.nc2.ft2.coverage.CoverageDatasetFactory;
import ucar.nc2.ft2.coverage.SubsetParams;
import ucar.nc2.ft2.coverage.writer.CoverageAsPoint;
import ucar.nc2.write.NetcdfFileFormat;
import ucar.unidata.geoloc.LatLonPoint;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test CoverageAsPoint */
@NeedsCdmUnitTest
public class TestCoverageAsPointFileWriter {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/03061219_ruc.nc",
        Lists.newArrayList("P_sfc", "P_trop"), NetcdfFileFormat.NETCDF3});
    return result;
  }

  private String endpoint;
  private List<String> covList;
  private NetcdfFileFormat version;

  

  @TempDir
  public File tempFolder;

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void writeTestFile(String endpoint, List<String> covList, NetcdfFileFormat version) throws IOException, InvalidRangeException {
    this.endpoint = endpoint;
      this.covList = covList;
      this.version = version;
    System.out.printf("Test Dataset %s%n", endpoint);
    File tempFile = File.createTempFile("temp", null, tempFolder);
    System.out.printf(" write to %s%n", tempFile.getAbsolutePath());

    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gds = cc.getCoverageCollections().get(0);

      for (String covName : covList) {
        Assertions.assertNotNull(gds.findCoverage(covName), covName);
      }

      SubsetParams params = new SubsetParams();
      params.setVariables(covList);
      params.setLatLonPoint(LatLonPoint.create(35.0, -140.0));

      CoverageAsPoint writer = new CoverageAsPoint(gds, covList, params);
      FeatureDatasetPoint fdp = writer.asFeatureDatasetPoint();
      Assertions.assertEquals(1, fdp.getPointFeatureCollectionList().size());

      DsgFeatureCollection fc = fdp.getPointFeatureCollectionList().get(0);

      CFPointWriter.writeFeatureCollection(fdp, tempFile.getAbsolutePath(), NetcdfFileFormat.NETCDF3);
    }

    // open the new file as a Coverage
    try (FeatureDatasetCoverage gcs = CoverageDatasetFactory.open(tempFile.getPath())) {
      Assertions.assertNull(gcs, tempFile.getPath());
    }

    // open the new file as a Grid
    try (GridDataset gds = GridDataset.open(tempFile.getPath())) {
      Assertions.assertEquals(0, gds.getGrids().size());
    }

    // open the new file as a Point Feature dataset
    Formatter errlog = new Formatter();
    try (FeatureDataset fd =
        FeatureDatasetFactoryManager.open(FeatureType.ANY_POINT, tempFile.getPath(), null, errlog)) {
      Assertions.assertNotNull(fd, tempFile.getPath());
      Assertions.assertEquals(FeatureType.STATION, fd.getFeatureType());

      for (String covName : covList)
        Assertions.assertNotNull(fd.getDataVariable(covName), covName);

      FeatureDatasetPoint fdp = (FeatureDatasetPoint) fd;
      Assertions.assertEquals(1, fdp.getPointFeatureCollectionList().size());
      DsgFeatureCollection fc = fdp.getPointFeatureCollectionList().get(0);
      Assertions.assertNotNull(fc, "FeatureCollection");
      Assertions.assertEquals(FeatureType.STATION, fc.getCollectionFeatureType());

      StationTimeSeriesFeatureCollection stColl = (StationTimeSeriesFeatureCollection) fc;
      Assertions.assertEquals(1, stColl.getStationFeatures().size());

      int count = 0;
      StationTimeSeriesFeature curr = null;
      for (StationTimeSeriesFeature stn : stColl) {
        count++;
        curr = stn;
      }
      Assertions.assertEquals(1, count);
      Assertions.assertNotNull(curr, "single station");

      count = 0;
      for (PointFeature pf : curr) {
        count++;
      }
      Assertions.assertEquals(2, count);
    }

  }
}
