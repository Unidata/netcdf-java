/*
 * Copyright (c) 2022-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.unidata.io;

import static com.google.common.truth.Truth.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.unidata.io.RandomAccessFile.CacheState;

import java.io.File;

public class TestRandomAccessFileCache {

  @TempDir
  public static File tempFolder;

  private static RandomAccessFile testFile;
  private static final String TEST_FILE_PATH = "src/test/data/preserveLineEndings/testUTF8.txt";

  @BeforeAll
  public static void enableCache() {
    RandomAccessFile.enableDefaultGlobalFileCache();
  }

  @AfterAll
  public static void shutdownCache() {
    RandomAccessFile.setGlobalFileCache(null);
  }

  @BeforeEach
  public void setUpTestFile() throws IOException {
    testFile = RandomAccessFile.acquire(TEST_FILE_PATH);
  }

  @AfterEach
  public void cleanUpTestFile() throws IOException {
    testFile.close();
  }

  @Test
  public void shouldReturnInUseWhenFileIsAcquired() {
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.IN_USE);
  }

  @Test
  public void shouldReturnNotInUseWhenFileIsClosed() throws IOException {
    testFile.close();
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.NOT_IN_USE);
  }

  @Test
  public void shouldReturnNotInCacheWhenFileNotInCacheIsClosed() throws IOException {
    testFile.setFileCache(null);
    testFile.close();
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.NOT_IN_CACHE);
  }

  @Test
  public void shouldReturnNotInUseWhenFileIsClosedTwice() throws IOException {
    testFile.close();
    testFile.close();
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.NOT_IN_USE);
  }

  @Test
  public void shouldReturnNotInUseWhenFileIsReleased() {
    testFile.release();
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.NOT_IN_USE);
  }

  @Test
  public void shouldReturnInUseWhenFileIsReacquired() {
    testFile.reacquire();
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.IN_USE);
  }

  @Test
  public void shouldReturnNotInCacheWhenFileCacheIsReset() {
    testFile.setFileCache(null);
    assertThat(testFile.getCacheState()).isEqualTo(CacheState.NOT_IN_CACHE);
  }

  @Test
  public void shouldReturnNotInCacheForNewRaf() throws IOException {
    final RandomAccessFile raf =
        new RandomAccessFile(File.createTempFile("temp", null, tempFolder).getAbsolutePath(), "r", 0);
    assertThat(raf.getCacheState()).isEqualTo(CacheState.NOT_IN_CACHE);
  }
}
