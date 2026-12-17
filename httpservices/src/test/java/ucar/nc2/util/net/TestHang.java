/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

/**
 * Re: github issue https://github.com/Unidata/thredds/issues/431
 * Test that a single HTTPSession with many method invocations
 * does not hang properly releases the connections.
 */

package ucar.nc2.util.net;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.httpservices.HTTPException;
import ucar.httpservices.HTTPFactory;
import ucar.httpservices.HTTPMethod;
import ucar.httpservices.HTTPSession;
import ucar.unidata.util.test.DapTestContainer;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Test accessing a number of urls
 * with at least one being non-existent
 */

public class TestHang {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  static final int NCONN = 3;

  static final Integer[] XFAIL = new Integer[] {0};

  static private HTTPSession session;

  protected static final String server = "http://" + DapTestContainer.DTS_PATH;

  protected static final String url = server + "/test.%02d.dds";

  static boolean isxfail(int x) {
    for (Integer i : XFAIL) {
      if (i == x)
        return true;
    }
    return false;
  }

  public static List<Object[]> getTestParameters() {
    List<Object[]> result = new ArrayList<>();
    for (int i = 0; i < NCONN; i++) {
      result.add(new Object[] {(Integer) i});
    }
    return result;
  }

  @BeforeAll
  public static void setupCorrect() throws HTTPException {
    HTTPSession sess = HTTPFactory.newSession(server);
    session = sess;
  }

  ///////////

  Integer datasetno;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void testSession(Integer i) throws Exception {
    this.datasetno = i;
    String fullUrl = String.format(url, this.datasetno);
    try (HTTPMethod m = HTTPFactory.Get(session, fullUrl)) {
      logger.debug("Connecting to {}", fullUrl);
      int status = 0;
      try {
        status = m.execute();
      } catch (Exception e) {
        e.printStackTrace();
        status = 500;
      }
      logger.debug("    return from {} status= {}", fullUrl, status);
      if (isxfail(this.datasetno))
        Assertions.assertTrue(status == 404, "Expected 404: return status: " + status);
      else
        Assertions.assertTrue(status == 200, "Expected 200: return status: " + status);
    }
  }
}
