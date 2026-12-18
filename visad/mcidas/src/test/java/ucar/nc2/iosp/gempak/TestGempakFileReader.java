/*
 * Copyright (c) 2023-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.gempak;

import static com.google.common.truth.Truth.assertThat;

import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.nc2.NetcdfFile;
import ucar.unidata.io.RandomAccessFile;

public class TestGempakFileReader {

  @TempDir
  public static File tempFolder;
  GempakStationFileIOSP gempakStationFileIOSP;

  @BeforeEach
  public void createGempakIosp() throws IOException {
    final File tempFile = File.createTempFile("temp", null, tempFolder);
    final RandomAccessFile randomAccessFile = new RandomAccessFile(tempFile.getAbsolutePath(), "r");

    gempakStationFileIOSP = new GempakSurfaceIOSP();
    // This also initializes a GempakFileReader which stores this RandomAccessFile
    gempakStationFileIOSP.open(randomAccessFile, NetcdfFile.builder().build(), null);
    assertThat(gempakStationFileIOSP.gemreader.rf).isNotNull();
  }

  @Test
  public void shouldCloseResources() throws IOException {
    gempakStationFileIOSP.close();
    assertThat(gempakStationFileIOSP.gemreader.rf).isNull();
  }

  @Test
  public void shouldReleaseResources() throws IOException {
    gempakStationFileIOSP.release();
    assertThat(gempakStationFileIOSP.gemreader.rf).isNull();
  }

  @Test
  public void shouldReacquireResources() throws IOException {
    gempakStationFileIOSP.reacquire();
    assertThat(gempakStationFileIOSP.gemreader.rf).isNotNull();
  }
}
