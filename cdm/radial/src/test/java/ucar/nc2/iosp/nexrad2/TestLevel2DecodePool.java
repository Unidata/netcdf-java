/*
 * Copyright (c) 2026-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.iosp.nexrad2;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ucar.nc2.util.DiskCache;
import ucar.unidata.io.RandomAccessFile;
import ucar.unidata.util.test.TestDir;
import ucar.unidata.util.test.category.NeedsCdmUnitTest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Decoding the blocks of compressed AR2V files on the shared decode pool. */
@NeedsCdmUnitTest
public class TestLevel2DecodePool {
  private static final String dir = TestDir.cdmUnitTestDir + "formats/nexrad/level2/";
  private static final Path source = Paths.get(dir + "Level2_KDIX_20150626_0639.ar2v");

  @TempDir
  public File tempFolder;

  @AfterEach
  public void restoreDefaults() {
    Level2DecodePool.beforeDecodeHook = null;
    Level2DecodePool.shutdown();
    Level2DecodePool.resetConfiguration();
  }

  @Test
  public void noPoolThreadsWhenDisabled() throws IOException {
    Level2DecodePool.configure(0, 0);
    int started = Level2DecodePool.threadsStarted.get();
    uncompress(copyOfSource("inline"));
    assertThat(Level2DecodePool.current()).isNull();
    assertThat(Level2DecodePool.threadsStarted.get()).isEqualTo(started);
  }

  @Test
  public void failurePartwayReturnsAdmission() throws IOException {
    Level2DecodePool.configure(2, 4);
    File compressed = new File(tempFolder, "truncated.ar2v");
    byte[] all = Files.readAllBytes(source);
    Files.write(compressed.toPath(), Arrays.copyOf(all, all.length / 2));

    assertThrows(IOException.class, () -> uncompress(compressed));

    assertAllAdmissionsReturned();
    assertThat(new File(compressed.getPath() + ".uncompress").exists()).isFalse();
    assertNoTempFiles();
  }

  @Test
  public void shutdownDuringDecodingFailsWaitingOpensAndALaterOpenWorks() throws Exception {
    // one thread, two files admitted at once, one block of each in flight
    Level2DecodePool.configure(1, 2);
    CountDownLatch decoding = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    Level2DecodePool.beforeDecodeHook = () -> {
      decoding.countDown();
      try {
        release.await(60, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        throw new IllegalStateException("decode interrupted", e);
      }
    };
    File running = copyOfSource("running");
    File queued = copyOfSource("queued");

    AtomicReference<Throwable> runningFailure = new AtomicReference<>();
    Thread first = startOpen(running, runningFailure);
    assertThat(decoding.await(30, TimeUnit.SECONDS)).isTrue();
    AtomicReference<Throwable> queuedFailure = new AtomicReference<>();
    Thread second = startOpen(queued, queuedFailure);
    Level2DecodePool pool = Level2DecodePool.current();
    long deadline = System.currentTimeMillis() + 30_000;
    while (pool.executor.getQueue().isEmpty() && System.currentTimeMillis() < deadline) {
      Thread.sleep(5);
    }
    assertThat(pool.executor.getQueue()).isNotEmpty();

    // interrupts the running block and cancels the queued one
    Nexrad2IOServiceProvider.shutdownDecodePool();
    release.countDown();
    first.join(60_000);
    second.join(60_000);

    assertThat(runningFailure.get()).isInstanceOf(IOException.class);
    assertThat(queuedFailure.get()).isInstanceOf(IOException.class);
    assertThat(new File(running.getPath() + ".uncompress").exists()).isFalse();
    assertThat(new File(queued.getPath() + ".uncompress").exists()).isFalse();
    assertNoTempFiles();

    // a new pool is created on demand
    Level2DecodePool.beforeDecodeHook = null;
    assertThat(uncompress(running).created).isTrue();
    assertThat(Level2DecodePool.current()).isNotSameInstanceAs(pool);
  }

  @Test
  public void negativeThreadCountIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> Nexrad2IOServiceProvider.setDecodeThreads(-1));
  }

  @Test
  public void reusesFreshCache() throws IOException {
    File compressed = copyOfSource("fresh-cache");
    int decompressionsBefore = Level2Uncompressor.decompressions.get();

    Level2Uncompressor.Result first = uncompress(compressed);
    Level2Uncompressor.Result second = uncompress(compressed);

    assertThat(first.created).isTrue();
    assertThat(second.created).isFalse();
    assertThat(Level2Uncompressor.decompressions.get()).isEqualTo(decompressionsBefore + 1);
  }

  @Test
  public void redecompressesWhenSourceIsNewerThanCache() throws IOException {
    File compressed = copyOfSource("stale-cache");
    long sourceModified = System.currentTimeMillis() - 10_000;
    assertThat(compressed.setLastModified(sourceModified)).isTrue();

    Level2Uncompressor.Result first = uncompress(compressed);
    assertThat(first.created).isTrue();
    assertThat(first.file.setLastModified(sourceModified - 1_000)).isTrue();

    Level2Uncompressor.Result second = uncompress(compressed);

    assertThat(second.created).isTrue();
    assertThat(second.file.lastModified()).isAtLeast(sourceModified);
  }

  @Test
  public void redecompressesStaleCacheInDiskCacheRoot() throws IOException {
    String previousRoot = DiskCache.getRootDirectory();
    File cacheRoot = Files.createDirectories(tempFolder.toPath().resolve("disk-cache-root")).toFile();
    try {
      DiskCache.setRootDirectory(cacheRoot.getAbsolutePath());
      DiskCache.setCachePolicy(true);

      File compressed = copyOfSource("stale-cache-in-root");
      long sourceModified = System.currentTimeMillis() - 10_000;
      assertThat(compressed.setLastModified(sourceModified)).isTrue();

      Level2Uncompressor.Result first = uncompress(compressed);
      assertThat(first.created).isTrue();
      assertThat(first.file.setLastModified(sourceModified - 1_000)).isTrue();

      Level2Uncompressor.Result second = uncompress(compressed);

      assertThat(second.created).isTrue();
      assertThat(second.file.lastModified()).isAtLeast(sourceModified);
    } finally {
      DiskCache.setCachePolicy(false);
      DiskCache.setRootDirectory(previousRoot);
    }
  }

  private static void blockUntil(CountDownLatch decoding, CountDownLatch release) {
    decoding.countDown();
    try {
      release.await(60, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static Thread startOpen(File compressed, AtomicReference<Throwable> failure) {
    Thread open = new Thread(() -> {
      try {
        uncompress(compressed);
      } catch (Throwable t) {
        failure.set(t);
      }
    }, "open-" + compressed.getParentFile().getName());
    open.start();
    return open;
  }

  private static Level2Uncompressor.Result uncompress(File compressed) throws IOException {
    try (RandomAccessFile raf = new RandomAccessFile(compressed.getPath(), "r")) {
      return Level2Uncompressor.ensureUncompressed(raf);
    }
  }

  private File copyOfSource(String subdir) throws IOException {
    File copy = new File(Files.createDirectories(tempFolder.toPath().resolve(subdir)).toFile(),
        source.getFileName().toString());
    Files.copy(source, copy.toPath());
    return copy;
  }

  private static void assertAllAdmissionsReturned() {
    Level2DecodePool pool = Level2DecodePool.current();
    if (pool != null) {
      assertThat(pool.admissions.availablePermits()).isEqualTo(pool.maxFiles);
    }
  }

  private void assertNoTempFiles() throws IOException {
    try (java.util.stream.Stream<Path> files = Files.walk(tempFolder.toPath())) {
      assertThat(files.filter(p -> p.toString().endsWith(".tmp")).count()).isEqualTo(0);
    }
  }
}
