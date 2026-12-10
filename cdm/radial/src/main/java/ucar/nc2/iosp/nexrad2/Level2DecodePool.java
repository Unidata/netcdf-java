/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.nexrad2;

import ucar.unidata.io.bzip2.BZip2ReadException;
import ucar.unidata.io.bzip2.CBZip2InputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread pool for decoding the bzip2 blocks of compressed AR2V files.
 * <p>
 * A file may have up to one block per pool thread submitted but not yet written (its window), and only
 * {@code maxBlocksInFlight / window} files are decoded at once. Also bounds the decoded blocks
 * held in memory to {@link #IN_FLIGHT_PROP}. Pool threads exit after {@link #KEEP_ALIVE_SECONDS}
 * seconds without work.
 * </p>
 */
final class Level2DecodePool {
  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(Level2DecodePool.class);

  // number of decode threads; 0 decodes on the calling thread.
  static final String THREADS_PROP = "ucar.nc2.iosp.nexrad2.decodeThreads";
  // maximum number of decoded blocks held in memory at once
  static final String IN_FLIGHT_PROP = "ucar.nc2.iosp.nexrad2.maxBlocksInFlight";

  static final long KEEP_ALIVE_SECONDS = 60;
  private static final int BLOCKS_IN_FLIGHT_PER_THREAD = 4;

  // Number of decode threads ever started (tracked for testing)
  static final AtomicInteger threadsStarted = new AtomicInteger();

  // Called by a pool thread before it decodes each block (tracked for testing).
  // Always null in production.
  static volatile Runnable beforeDecodeHook;

  private static int configuredThreads = threadsFromProperty();
  private static int configuredMaxInFlight; // 0: use the property, or the default
  private static Level2DecodePool current;

  final ThreadPoolExecutor executor;
  // Admits files for decoding (first come, first served)
  final Semaphore admissions;
  final int maxFiles;
  /** Maximum blocks of one file submitted but not yet written. */
  final int window;

  /** Reads the length-prefixed compressed blocks of a file in order. */
  interface BlockSource {
    /** @return the next compressed block, or null if there are no more */
    byte[] next() throws IOException;
  }

  private Level2DecodePool(int threads, int maxInFlight) {
    // one file can keep every thread busy, and files x window never exceeds maxInFlight
    this.window = Math.min(threads, maxInFlight);
    this.maxFiles = Math.max(1, maxInFlight / window);
    this.admissions = new Semaphore(maxFiles, true);
    // the queue never holds more than maxFiles x window tasks, because of admission
    this.executor = new ThreadPoolExecutor(threads, threads, KEEP_ALIVE_SECONDS, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), DecodeThread::new);
    this.executor.allowCoreThreadTimeOut(true); // an idle server holds no decode threads
  }

  /** @return the pool to use, created if needed, or null to decode on the calling thread */
  static synchronized Level2DecodePool get() {
    if (configuredThreads == 0) {
      return null;
    }
    if (current == null) {
      int maxInFlight = configuredMaxInFlight > 0 ? configuredMaxInFlight : maxInFlightFromProperty(configuredThreads);
      current = new Level2DecodePool(configuredThreads, maxInFlight);
    }
    return current;
  }

  /** @return the pool if it has been created, else null (used for testing) */
  static synchronized Level2DecodePool current() {
    return current;
  }

  /**
   * Change the pool's configuration. The current pool, if any, finishes the work already given to it and is
   * replaced by a new one on next use.
   *
   * @param threads number of decode threads; 0 decodes on the calling thread
   * @param maxInFlight maximum number of decoded blocks in memory at once; 0 uses the system property or the default
   */
  static synchronized void configure(int threads, int maxInFlight) {
    if (threads < 0 || maxInFlight < 0) {
      throw new IllegalArgumentException("threads and maxInFlight must be >= 0: " + threads + ", " + maxInFlight);
    }
    configuredThreads = threads;
    configuredMaxInFlight = maxInFlight;
    if (current != null) {
      current.executor.shutdown();
      current = null;
    }
  }

  static synchronized void setThreads(int threads) {
    configure(threads, configuredMaxInFlight);
  }

  /** Restore the configuration from the system properties (used for testing) */
  static synchronized void resetConfiguration() {
    configure(threadsFromProperty(), 0);
  }

  /**
   * Stop the pool's threads now. Requests waiting for blocks that have not been decoded yet fail with an
   * IOException. A later request creates a new pool.
   */
  static synchronized void shutdown() {
    if (current != null) {
      for (Runnable queued : current.executor.shutdownNow()) {
        // shutdownNow returns queued tasks without running them; cancel them so their waiters don't wait forever
        if (queued instanceof Future) {
          ((Future<?>) queued).cancel(false);
        }
      }
      current = null;
    }
  }

  private static int threadsFromProperty() {
    int dflt = Math.max(1, Runtime.getRuntime().availableProcessors() / 4);
    Integer value = Integer.getInteger(THREADS_PROP);
    if (value == null) {
      return dflt;
    }
    if (value < 0) {
      log.warn(THREADS_PROP + "=" + value + " is negative; using " + dflt);
      return dflt;
    }
    return value;
  }

  private static int maxInFlightFromProperty(int threads) {
    int dflt = BLOCKS_IN_FLIGHT_PER_THREAD * threads;
    Integer value = Integer.getInteger(IN_FLIGHT_PROP);
    if (value == null) {
      return dflt;
    }
    if (value < 1) {
      log.warn(IN_FLIGHT_PROP + "=" + value + " is less than 1; using " + dflt);
      return dflt;
    }
    return value;
  }

  /**
   * Decode every block from {@code source} and write the results to {@code out} in order. Blocks are decoded on the
   * pool if {@code pool} is not null, otherwise on the calling thread.
   */
  static void decode(Level2DecodePool pool, BlockSource source, OutputStream out) throws IOException {
    if (pool == null) {
      decodeOnCallingThread(null, source, out);
    } else {
      pool.decodeInOrder(source, out);
    }
  }

  private void decodeInOrder(BlockSource source, OutputStream out) throws IOException {
    try {
      admissions.acquire();
    } catch (InterruptedException e) {
      throw interrupted(e);
    }
    Deque<Future<byte[]>> pending = new ArrayDeque<>();
    try {
      byte[] block;
      while ((block = source.next()) != null) {
        if (pending.size() >= window) {
          writeOldest(pending, out);
        }
        Future<byte[]> future;
        try {
          future = submit(block);
        } catch (RejectedExecutionException e) {
          // the pool was shut down or reconfigured while this file was being decoded
          // finish it on this thread
          while (!pending.isEmpty()) {
            writeOldest(pending, out);
          }
          decodeOnCallingThread(block, source, out);
          return;
        }
        pending.addLast(future);
      }
      while (!pending.isEmpty()) {
        writeOldest(pending, out);
      }
    } finally {
      // only after a failure - these blocks will not be written
      for (Future<byte[]> future : pending) {
        future.cancel(false);
      }
      admissions.release();
    }
  }

  private Future<byte[]> submit(byte[] block) {
    return executor.submit(() -> {
      Runnable hook = beforeDecodeHook;
      if (hook != null) {
        hook.run();
      }
      Thread thread = Thread.currentThread();
      BlockDecoder decoder = thread instanceof DecodeThread ? ((DecodeThread) thread).decoder() : new BlockDecoder();
      int n = decoder.decode(block);
      return n < 0 ? new byte[0] : Arrays.copyOf(decoder.output(), n);
    });
  }

  private static void writeOldest(Deque<Future<byte[]>> pending, OutputStream out) throws IOException {
    out.write(result(pending.removeFirst()));
  }

  private static byte[] result(Future<byte[]> future) throws IOException {
    try {
      return future.get();
    } catch (InterruptedException e) {
      throw interrupted(e);
    } catch (CancellationException e) {
      throw new IOException("NEXRAD2 decode pool was shut down", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      throw new IOException("Failed to decode NEXRAD2 block: " + cause, cause);
    }
  }

  private static InterruptedIOException interrupted(InterruptedException e) {
    Thread.currentThread().interrupt();
    InterruptedIOException iioe = new InterruptedIOException("Interrupted while decoding NEXRAD2 file");
    iioe.initCause(e);
    return iioe;
  }

  /** Decode {@code first} (if not null) and the rest of {@code source} on the calling thread. */
  private static void decodeOnCallingThread(byte[] first, BlockSource source, OutputStream out) throws IOException {
    BlockDecoder decoder = new BlockDecoder();
    byte[] block = first != null ? first : source.next();
    while (block != null) {
      int n = decoder.decode(block);
      if (n >= 0) {
        out.write(decoder.output(), 0, n);
      }
      block = source.next();
    }
  }

  /** Decodes one block at a time, reusing its buffers. Not thread safe. */
  static final class BlockDecoder {
    private final CBZip2InputStream cbzip2 = new CBZip2InputStream();
    private final byte[] ubuff = new byte[40000];
    private byte[] obuff = new byte[40000];

    /**
     * Decode one length-prefixed block whose first two bytes are the "BZ" magic.
     *
     * @return the number of decoded bytes in {@link #output()}, or -1 if the block is corrupt and must be skipped
     */
    int decode(byte[] block) throws IOException {
      // an error reading the block header fails the file, as before
      cbzip2.setStream(new ByteArrayInputStream(block, 2, block.length - 2));
      int total = 0;
      int nread;
      try {
        while ((nread = cbzip2.read(ubuff)) != -1) {
          if (total + nread > obuff.length) {
            obuff = Arrays.copyOf(obuff, obuff.length * 2);
          }
          System.arraycopy(ubuff, 0, obuff, total, nread);
          total += nread;
        }
      } catch (BZip2ReadException e) {
        // skip a corrupted block, as before
        log.warn("Nexrad2IOSP.uncompress ", e);
        return -1;
      }
      if (log.isDebugEnabled()) {
        log.debug("  unpacked " + total + " num bytes " + (total / 2432.0) + " records");
      }
      return total;
    }

    byte[] output() {
      return obuff;
    }
  }

  /** A pool thread, which keeps one decoder (about 6 MB of buffers once used) for as long as it lives. */
  private static final class DecodeThread extends Thread {
    private BlockDecoder decoder;

    DecodeThread(Runnable r) {
      super(r, "nexrad2-decode-" + threadsStarted.incrementAndGet());
      setDaemon(true);
      // Set context classloader to null to hopefully prevents webapp classloader leaks
      // during hot redeployment (e.g. Tomcat and the TDS)
      setContextClassLoader(null);
    }

    BlockDecoder decoder() {
      if (decoder == null) {
        decoder = new BlockDecoder();
      }
      return decoder;
    }
  }
}
