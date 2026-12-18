/*
 * Copyright (c) 2012-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * Test TableParser.readTable
 *
 * @author caron
 * @since 4/19/12
 */
public class TestTableParser {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  ////////////////////////////////////////////////////////////////////////////////////
  static final String testName3 = "/resources/nj22/tables/nexrad.tbl";

  @Test
  public void testReadNexradTable() throws IOException {
    Class c = TableParser.class;
    InputStream is = c.getResourceAsStream(testName3);
    List<TableParser.Record> recs = TableParser.readTable(is, "3,15,54,60d,67d,73d", 50000);

    TableParser.Record rec = recs.get(0);
    Assertions.assertEquals("TLX", rec.get(0));
    Assertions.assertEquals("      000001", rec.get(1));
    Assertions.assertEquals(" OKLAHOMA_CITY/Norman             OK US", rec.get(2));
    Assertions.assertEquals(3532.0, (Double) rec.get(3), 0.1);
    Assertions.assertEquals(-9727.0, (Double) rec.get(4), 0.1);
    Assertions.assertEquals(370.0, (Double) rec.get(5), 0.1);

    rec = recs.get(20);
    Assertions.assertEquals("TWX", rec.get(0));
    Assertions.assertEquals("      000554", rec.get(1));
    Assertions.assertEquals(" TOPEKA/Alma                      KS US", rec.get(2));
    Assertions.assertEquals(3898.0, (Double) rec.get(3), 0.1);
    Assertions.assertEquals(-9622.0, (Double) rec.get(4), 0.1);
    Assertions.assertEquals(417.0, (Double) rec.get(5), 0.1);
  }

}
