/*
 * Copyright (c) 2022-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package thredds.inventory;

import static com.google.common.truth.Truth.assertThat;

import java.util.Arrays;
import java.util.List;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class TestCollectionGlob {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static List<Object[]> getTestParameters() {
    return Arrays.asList(new Object[][] {

        {"foo*.nc", "foo", 0},

        {"foo/*.nc", "foo/", 0},

        {"foo/*/bar.nc", "foo/", 1},

        {"**/bar.nc", "", 1},

        {"foo*/bar/baz.nc", "foo", 2},

        {"foo*/bar/**/baz.nc", "foo", Integer.MAX_VALUE},

    });
  }

  private String spec;
  private String root;
  private int depth;



  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void nominalGlobbing(String spec, String root, int depth) {
    this.spec = spec;
    this.root = root;
    this.depth = depth;
    CollectionGlob globber;
    globber = new CollectionGlob("fooName", spec, logger);
    assertThat(globber.root).isEqualTo(root);
    assertThat(globber.depth).isEqualTo(depth);
  }
}
