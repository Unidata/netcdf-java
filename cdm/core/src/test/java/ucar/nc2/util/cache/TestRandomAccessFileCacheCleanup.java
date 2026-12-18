/*
 * Copyright (c) 2023-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.util.cache;

import static com.google.common.truth.Truth.assertThat;

import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.unidata.io.RandomAccessFile;

@Disabled("Flaky test failing on GitHub")
public class TestRandomAccessFileCacheCleanup {

  @TempDir
  public static File tempFolder;

  private static FileCache cache;

  @BeforeAll
  public static void enableCache() {
    RandomAccessFile.shutdown();
    cache = new FileCache("RandomAccessFile", 0, 1, 1, 0, true);
    RandomAccessFile.setGlobalFileCache(cache);
    assertThat(cache.showCache().size()).isEqualTo(0);
  }

  @AfterAll
  public static void shutdownCache() {
    RandomAccessFile.shutdown();
    RandomAccessFile.setGlobalFileCache(null);
  }

  @Test
  public void shouldReleaseDeletedFileDuringCleanup() throws IOException {
    final File toDelete = File.createTempFile("temp", null, tempFolder);
    RandomAccessFile.acquire(toDelete.getAbsolutePath());
    RandomAccessFile.acquire(File.createTempFile("temp", null, tempFolder).getAbsolutePath());
    assertThat(cache.showCache().size()).isEqualTo(2);

    assertThat(toDelete.delete()).isTrue();
    cache.cleanup(1);
    assertThat(cache.showCache().size()).isEqualTo(1);
  }
}
