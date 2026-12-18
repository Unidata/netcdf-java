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
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.nc2.dt.grid.GridDataset;
import ucar.nc2.ft2.coverage.*;
import ucar.nc2.ft2.coverage.writer.CFGridCoverageWriter;
import ucar.nc2.ffi.netcdf.NetcdfClibrary;
import ucar.nc2.write.NetcdfFileFormat;
import ucar.nc2.write.NetcdfFormatWriter;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import ucar.unidata.util.test.TestDir;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test CFGridCoverageWriter */
@NeedsCdmUnitTest
public class TestCoverageFileWriterP {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();

    // SRC
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ncss/GFS/CONUS_80km/GFS_CONUS_80km_20120227_0000.grib1",
        FeatureType.GRID, Lists.newArrayList("Temperature_isobaric"),
        new SubsetParams().set(SubsetParams.timePresent, true), NetcdfFileFormat.NETCDF3});

    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/03061219_ruc.nc", FeatureType.GRID,
        Lists.newArrayList("P_sfc", "P_trop"), null, NetcdfFileFormat.NETCDF3});
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/03061219_ruc.nc", FeatureType.GRID,
        Lists.newArrayList("P_sfc", "P_trop"), null, NetcdfFileFormat.NETCDF4});
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/03061219_ruc.nc", FeatureType.GRID,
        Lists.newArrayList("P_sfc", "P_trop", "T"), null, NetcdfFileFormat.NETCDF3});

    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/ECME_RIZ_201201101200_00600_GB", FeatureType.GRID,
        Lists.newArrayList("Surface_pressure_surface"), null, NetcdfFileFormat.NETCDF3}); // scalar runtime, ens
                                                                                          // coord
    result.add(new Object[] {TestDir.cdmUnitTestDir + "ft/coverage/testCFwriter.nc", FeatureType.GRID,
        Lists.newArrayList("PS", "Temperature"), null, NetcdfFileFormat.NETCDF3}); // both x,y and lat,lon

    // TwoD Best
    result.add(new Object[] {TestDir.cdmUnitTestDir + "gribCollections/gfs_2p5deg/gfs_2p5deg.ncx4", FeatureType.GRID,
        Lists.newArrayList("Soil_temperature_depth_below_surface_layer"), null, NetcdfFileFormat.NETCDF4});

    return result;
  }

  private String endpoint;
  private List<String> covList;
  private NetcdfFileFormat version;
  private FeatureType type;
  private SubsetParams params;

  

  @TempDir
  public File tempFolder;

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void writeTestFile(String endpoint, FeatureType type, List<String> covList, SubsetParams params,
      NetcdfFileFormat version) throws IOException, InvalidRangeException {
    this.endpoint = endpoint;
      this.type = type;
      this.covList = covList;
      this.version = version;
      this.params = (params != null) ? params : new SubsetParams();
    // skip test requiring netcdf4 if not present.
    if (version.isNetcdf4Format() && !NetcdfClibrary.isLibraryPresent()) {
      return;
    }
    System.out.printf("Test Dataset %s type %s%n", endpoint, type);
    File tempFile = File.createTempFile("temp", null, tempFolder);
    System.out.printf(" write to %s%n", tempFile.getAbsolutePath());

    // write the file
    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(endpoint)) {
      Assertions.assertNotNull(cc, endpoint);
      CoverageCollection gcs = cc.findCoverageDataset(type);

      for (String covName : covList)
        Assertions.assertNotNull(gcs.findCoverage(covName), covName);

      NetcdfFormatWriter.Builder writer =
          NetcdfFormatWriter.builder().setNewFile(true).setLocation(tempFile.getPath()).setFormat(version);
      CFGridCoverageWriter.Result result = CFGridCoverageWriter.write(gcs, covList, params, false, writer, -1);
      if (!result.wasWritten())
        throw new InvalidRangeException("Request failed: " + result.getErrorMessage());
    }

    // open the new file as a Coverage. Since its a netcdf file, it will open through the DtAdapter (!)
    try (FeatureDatasetCoverage cc = CoverageDatasetFactory.open(tempFile.getPath())) {
      Assertions.assertNotNull(cc, endpoint);
      Assertions.assertEquals(1, cc.getCoverageCollections().size());
      CoverageCollection gcs = cc.getCoverageCollections().get(0);

      for (String covName : covList) {
        Assertions.assertNotNull(gcs.findCoverage(covName), covName);
      }
    }

    // open the new file as a Grid
    try (GridDataset gds = GridDataset.open(tempFile.getPath())) {
      Assertions.assertNotNull(gds, tempFile.getPath());

      for (String covName : covList) {
        Assertions.assertNotNull(gds.findGridByName(covName), covName);
      }
    }

    // open the file as old style Grid
    try (NetcdfDataset nf = NetcdfDatasets.openDataset(tempFile.getPath())) {
      ucar.nc2.dt.grid.GridDataset dtDataset = new ucar.nc2.dt.grid.GridDataset(nf);
      for (String covName : covList)
        Assertions.assertNotNull(dtDataset.findGridByName(covName), covName);
    }

  }

}
