/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.grib.grib2.table;

import static com.google.common.truth.Truth.assertThat;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import ucar.nc2.grib.grib2.table.WmoTemplateTables.Field;
import ucar.nc2.grib.grib2.table.WmoTemplateTables.TemplateTable;

public class TestWmoTemplateTables {

  @Test
  public void testWmoTableConsistency() throws IOException {
    WmoTemplateTables tables = WmoTemplateTables.getInstance();
    for (TemplateTable table : tables.getTemplateTables()) {
      for (Field fld : table.getFlds()) {
        assertThat(fld.getContent() != null);
      }
    }
  }
}
