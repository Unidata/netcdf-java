/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.nexrad2;

import ucar.nc2.util.DiskCache;
import ucar.unidata.io.RandomAccessFile;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Produces the uncompressed ({@code .uncompress}) cache file for a bzip2-compressed AR2V file.
 * <p>
 * Concurrent requests for the same file within one JVM share a single decompression. An existing cache file is
 * refreshed when its modification time is older than the source's, if the source modification time is available.
 * Updates that do not advance the source modification time, including those hidden by coarse timestamp resolution,
 * cannot be detected.
 * The file is written under a temporary name in the same directory and renamed into place when complete, so a
 * cache file that exists under its final name is always complete.
 */
final class Level2Uncompressor {
  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(Level2Uncompressor.class);

  private static final int OUTPUT_BUFFER_SIZE = 1 << 20;

  /** Work in progress, keyed by the location of the cache file as passed to DiskCache. Package-private for tests. */
  static final ConcurrentHashMap<String, CompletableFuture<Void>> inFlight = new ConcurrentHashMap<>();

  /** Number of decompressions performed; for testing. */
  static final AtomicInteger decompressions = new AtomicInteger();

  private static volatile boolean warnedNonAtomicMove;

  private Level2Uncompressor() {}

  /** The cache file, and whether this call created it. */
  static final class Result {
    final File file;
    final boolean created;

    private Result(File file, boolean created) {
      this.file = file;
      this.created = created;
    }
  }

  /**
   * Make sure the complete uncompressed version of {@code compressed} exists and is not older than the source,
   * when the source modification time is available.
   *
   * @param compressed the compressed AR2V file; its file pointer may be moved
   * @return the uncompressed file, and whether this call created it
   * @throws IOException if decompression fails, here or in the concurrent call this one waited for
   */
  static Result ensureUncompressed(RandomAccessFile compressed) throws IOException {
    String location = compressed.getLocation() + ".uncompress";
    while (true) {
      CompletableFuture<Void> mine = new CompletableFuture<>();
      CompletableFuture<Void> existing = inFlight.putIfAbsent(location, mine);
      if (existing != null) {
        // Another thread is checking for or creating this file: wait for it, then look again.
        await(existing, location);
        // normally already removed; never loop on a finished entry
        inFlight.remove(location, existing);
        continue;
      }
      Result result;
      try {
        // DiskCache.getFileStandardPolicy may create and delete a temp file at the normal location when the file
        // does not exist yet
        File cachedFile = DiskCache.peekFileStandardPolicy(location);
        long sourceModified = compressed.getLastModified();
        boolean stale = cachedFile != null && sourceModified > 0 && cachedFile.lastModified() < sourceModified;
        File ufile = DiskCache.getFileStandardPolicy(location);
        boolean created = false;
        boolean replacingStaleCache = stale && ufile.equals(cachedFile);
        if (!isComplete(ufile) || replacingStaleCache) {
          if (replacingStaleCache) {
            log.debug("uncompressed cache {} is older than source {}; recreating", ufile.getPath(),
                compressed.getLocation());
          }
          decompressToFile(compressed, ufile, replacingStaleCache);
          created = true;
        }
        result = new Result(ufile, created);
      } catch (Throwable t) {
        // A failure is not remembered so the next open tries again.
        inFlight.remove(location, mine);
        mine.completeExceptionally(t);
        throw t;
      }
      // Remove before completing, so that waiters do not find this finished entry.
      inFlight.remove(location, mine);
      mine.complete(null);
      return result;
    }
  }

  private static boolean isComplete(File ufile) {
    return ufile.exists() && ufile.length() > 0;
  }

  private static void await(CompletableFuture<Void> future, String location) throws IOException {
    try {
      future.get();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      InterruptedIOException iioe = new InterruptedIOException("Interrupted waiting for " + location);
      iioe.initCause(e);
      throw iioe;
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      throw new IOException("Failed to create " + location + ": " + cause, cause);
    }
  }

  private static void decompressToFile(RandomAccessFile compressed, File ufile, boolean replacingStaleCache)
      throws IOException {
    decompressions.incrementAndGet();
    File tmp = File.createTempFile(ufile.getName() + ".", ".tmp", ufile.getAbsoluteFile().getParentFile());
    try {
      try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(tmp.toPath()), OUTPUT_BUFFER_SIZE)) {
        decompress(compressed, out);
      }
      publish(tmp, ufile, replacingStaleCache);
      if (log.isDebugEnabled()) {
        log.debug("made uncompressed file= {}", ufile.getPath());
      }
    } finally {
      // nothing to do after a successful rename; otherwise don't leave a partial file around
      if (tmp.exists() && !tmp.delete()) {
        log.warn("failed to delete temporary uncompressed file {}", tmp.getPath());
      }
    }
  }

  /** Atomically move the finished temporary file to its final name. */
  private static void publish(File tmp, File ufile, boolean replacingStaleCache) throws IOException {
    try {
      Files.move(tmp.toPath(), ufile.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      if (!warnedNonAtomicMove) {
        warnedNonAtomicMove = true;
        log.warn(
            "Atomic rename not supported for {}; uncompressed NEXRAD files there are moved into place non-atomically",
            ufile.getParent());
      }
      Files.move(tmp.toPath(), ufile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      if (isComplete(ufile)) {
        if (replacingStaleCache) {
          log.warn("could not replace stale uncompressed cache {}, using the existing file", ufile.getPath(), e);
        } else {
          log.debug("could not replace {}, using the existing file", ufile.getPath(), e);
        }
        return;
      }
      throw e;
    }
  }

  /**
   * Write the uncompressed equivalent of {@code inputRaf} to {@code out}: the 24-byte volume header, followed by each
   * bzip2 block decompressed.
   */
  private static void decompress(RandomAccessFile inputRaf, OutputStream out) throws IOException {
    inputRaf.seek(0);
    byte[] header = new byte[Level2Record.FILE_HEADER_SIZE];
    int bytesRead = inputRaf.read(header);
    if (bytesRead != header.length) {
      throw new IOException("Error reading NEXRAD2 header -- got " + bytesRead + " rather than" + header.length);
    }
    out.write(header);

    Level2DecodePool.decode(Level2DecodePool.get(), new BlockReader(inputRaf), out);
  }

  /** Reads the length-prefixed bzip2 blocks that follow the volume header. */
  private static final class BlockReader implements Level2DecodePool.BlockSource {
    private final RandomAccessFile raf;
    private boolean done;

    BlockReader(RandomAccessFile raf) {
      this.raf = raf;
    }

    @Override
    public byte[] next() throws IOException {
      if (done) {
        return null;
      }
      int numCompBytes;
      try {
        numCompBytes = raf.readInt();
      } catch (EOFException ee) {
        log.debug("got EOFException");
        done = true;
        return null; // assume this is ok?
      }
      if (numCompBytes == -1) {
        if (log.isDebugEnabled()) {
          log.debug("  done: numCompBytes=-1 ");
        }
        done = true;
        return null;
      }
      if (log.isDebugEnabled()) {
        log.debug("reading compressed bytes {} input starts at {}", numCompBytes, raf.getFilePointer());
      }

      /*
       * If the last block has a negative number of bytes assume that it
       * is the last block keep chugging along.
       */
      if (numCompBytes < 0) {
        if (log.isDebugEnabled()) {
          log.debug("last block? {}", numCompBytes);
        }
        numCompBytes = -numCompBytes;
        done = true;
      }
      byte[] buf = new byte[numCompBytes];
      raf.readFully(buf);
      return buf;
    }
  }
}
