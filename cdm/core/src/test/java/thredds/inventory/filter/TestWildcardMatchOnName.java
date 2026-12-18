/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package thredds.inventory.filter;

import com.google.re2j.Matcher;
import org.junit.jupiter.api.Test;

public class TestWildcardMatchOnName {

  @Test
  public void testStuff() {
    WildcardMatchOnName m = new WildcardMatchOnName("ECMWF_GNERA_d000..20121001");
    Matcher matcher = m.pattern.matcher("ECMWF_GNERA_d0002.20121001");
    System.out.printf("%s%n", matcher.matches());
  }

}
