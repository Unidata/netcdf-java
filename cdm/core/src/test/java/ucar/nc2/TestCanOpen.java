/*
 * Copyright (c) 1998-2019 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2;

import static com.google.common.truth.Truth.assertThat;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import ucar.unidata.util.test.TestDir;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
public class TestCanOpen {

  private String filename;

  

  public static List<String> files() {
    List<String> files = Arrays.asList("example1.nc", "testSpecialAttributes.nc4", "chunked.h5");

    return files.stream().map(relFile -> TestDir.cdmLocalTestDataDir + relFile).collect(Collectors.toList());
  }

  @ParameterizedTest
  @MethodSource("files")
  public void testCanOpen(String filename) throws IOException {
    this.filename = filename;
    assertThat(NetcdfFiles.canOpen(filename)).isTrue();
  }

}
