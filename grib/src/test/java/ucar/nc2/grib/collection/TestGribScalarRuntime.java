/* See LICENSE for license information. */

package ucar.nc2.grib.collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.nc2.Attribute;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.nc2.time.CalendarDateUnit;


public class TestGribScalarRuntime {
  @Test
  public void sharedRuntimeAcrossTimeAxes(@TempDir Path tempDir) throws IOException {
    Path file = tempDir.resolve("mixed-runs.grib2");
    // Three variables with one, two and three forecast steps; the first and last share a run.
    byte[] message = Files.readAllBytes(Paths.get("../grib/src/test/data/cosmo-eu.grib2"));
    ByteBuffer fields = ByteBuffer.wrap(message);
    int pds = 16;
    while (message[pds + 4] != 4) {
      pds += fields.getInt(pds);
    }
    int[][] variables = {{0, 0, 6}, {0, 6, 12}, {2, 2, 6}};
    try (OutputStream out = Files.newOutputStream(file)) {
      for (int i = 0; i < variables.length; i++) {
        message[16 + 16] = (byte) variables[i][2]; // Identification section: UTC run hour.
        message[pds + 9] = (byte) variables[i][0]; // PDT 4.0: parameter category and number.
        message[pds + 10] = (byte) variables[i][1];
        for (int step = 1; step <= i + 1; step++) {
          fields.putInt(pds + 18, step); // Forecast time.
          out.write(message);
        }
      }
    }

    try (NetcdfFile legacy = NetcdfFile.open(file.toString()); NetcdfFile builder = NetcdfFiles.open(file.toString())) {
      checkRuntimes(legacy);
      checkRuntimes(builder);
    }
  }

  private static void checkRuntimes(NetcdfFile nc) throws IOException {
    int count = 0;
    for (Variable field : nc.getVariables()) {
      Attribute parameter = field.findAttribute("Grib2_Parameter");
      if (parameter == null) {
        continue;
      }
      String name = field.findAttributeString("coordinates", "").split(" ")[0];
      Variable runtime = nc.findVariable(name);
      assertNotNull(runtime, field.getShortName());
      String hour = parameter.getNumericValue(2).intValue() == 6 ? "12" : "06";
      CalendarDateUnit unit = CalendarDateUnit.of("proleptic_gregorian", runtime.getUnitsString());
      assertEquals("2010-03-29T" + hour + ":00:00Z", unit.makeCalendarDate(runtime.readScalarDouble()).toString(),
          field.getShortName());
      count++;
    }
    assertEquals(3, count);
  }
}
