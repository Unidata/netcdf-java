/*
 * Copyright (c) 2022-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.hdf5;

import static com.google.common.truth.Truth.assertThat;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.NetcdfFile;
import ucar.nc2.iosp.IOServiceProvider;
import ucar.unidata.util.test.TestDir;

public class TestH5iosp {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final String TEST_FILE = TestDir.cdmLocalTestDataDir + "hdf5/structmetadata_eos.h5";

  private NetcdfFile netcdfFile;
  private H5iosp h5iosp;

  @BeforeEach
  public void open() throws Exception {
    netcdfFile = NetcdfFile.open(TEST_FILE);
    final IOServiceProvider iosp = netcdfFile.getIosp();
    assertThat(iosp).isInstanceOf(H5iosp.class);
    h5iosp = (H5iosp) iosp;
    assertThat(h5iosp).isNotNull();
  }

  @AfterEach
  public void close() throws Exception {
    netcdfFile.close();
  }

  @Test
  public void shouldReleaseRafs() throws IOException {
    assertThat(h5iosp.getRandomAccessFile()).isNotNull();
    assertThat(h5iosp.getHeader().getRandomAccessFile()).isNotNull();

    netcdfFile.release();

    assertThat(h5iosp.getRandomAccessFile()).isNull();
    assertThat(h5iosp.getHeader().getRandomAccessFile()).isNull();
  }

  @Test
  public void shouldCloseRafs() throws IOException {
    assertThat(h5iosp.getRandomAccessFile()).isNotNull();
    assertThat(h5iosp.getHeader().getRandomAccessFile()).isNotNull();

    netcdfFile.close();

    assertThat(h5iosp.getRandomAccessFile()).isNull();
    assertThat(h5iosp.getHeader().getRandomAccessFile()).isNull();
  }
}
