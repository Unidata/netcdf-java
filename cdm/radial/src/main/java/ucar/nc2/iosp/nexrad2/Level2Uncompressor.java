/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.iosp.nexrad2;

import ucar.nc2.util.DiskCache;
import ucar.unidata.io.RandomAccessFile;
import ucar.unidata.io.bzip2.BZip2ReadException;
import ucar.unidata.io.bzip2.CBZip2InputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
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
 * Concurrent requests for the same file within one JVM share a single decompression: the first caller does the work
 * and the others wait for it. The file is written under a temporary name in the same directory and renamed into
 * place when complete, so a cache file that exists under its final name is always complete, even when several
 * processes share the cache directory.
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
   * Make sure the complete uncompressed version of {@code compressed} exists, creating it if necessary.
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
        // does not exist yet, so it must not run while another thread in this JVM creates that file.
        File ufile = DiskCache.getFileStandardPolicy(location);
        boolean created = false;
        if (!isComplete(ufile)) {
          decompressToFile(compressed, ufile);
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

  private static void decompressToFile(RandomAccessFile compressed, File ufile) throws IOException {
    decompressions.incrementAndGet();
    File tmp = File.createTempFile(ufile.getName() + ".", ".tmp", ufile.getAbsoluteFile().getParentFile());
    try {
      try (OutputStream out = new BufferedOutputStream(new FileOutputStream(tmp), OUTPUT_BUFFER_SIZE)) {
        decompress(compressed, out);
      }
      publish(tmp, ufile);
      if (log.isDebugEnabled()) {
        log.debug("made uncompressed file= " + ufile.getPath());
      }
    } finally {
      // nothing to do after a successful rename; otherwise don't leave a partial file around
      if (tmp.exists() && !tmp.delete()) {
        log.warn("failed to delete temporary uncompressed file " + tmp.getPath());
      }
    }
  }

  /** Atomically move the finished temporary file to its final name. */
  private static void publish(File tmp, File ufile) throws IOException {
    try {
      Files.move(tmp.toPath(), ufile.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      if (!warnedNonAtomicMove) {
        warnedNonAtomicMove = true;
        log.warn("Atomic rename not supported for " + ufile.getParent()
            + "; uncompressed NEXRAD files there are moved into place non-atomically");
      }
      Files.move(tmp.toPath(), ufile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      if (isComplete(ufile)) {
        log.debug("could not replace " + ufile.getPath() + ", using the existing file", e);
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

    boolean eof = false;
    int numCompBytes;
    byte[] ubuff = new byte[40000];
    byte[] obuff = new byte[40000];
    long outputSize = header.length;

    CBZip2InputStream cbzip2 = new CBZip2InputStream();
    while (!eof) {
      try {
        numCompBytes = inputRaf.readInt();
        if (numCompBytes == -1) {
          if (log.isDebugEnabled()) {
            log.debug("  done: numCompBytes=-1 ");
          }
          break;
        }
      } catch (EOFException ee) {
        log.debug("got EOFException");
        break; // assume this is ok?
      }

      if (log.isDebugEnabled()) {
        log.debug("reading compressed bytes " + numCompBytes + " input starts at " + inputRaf.getFilePointer()
            + "; output starts at " + outputSize);
      }

      /*
       * If the last block has a negative number of bytes assume that it
       * is the last block keep chugging along.
       */
      if (numCompBytes < 0) {
        if (log.isDebugEnabled()) {
          log.debug("last block?" + numCompBytes);
        }
        numCompBytes = -numCompBytes;
        eof = true;
      }
      byte[] buf = new byte[numCompBytes];
      inputRaf.readFully(buf);
      ByteArrayInputStream bis = new ByteArrayInputStream(buf, 2, numCompBytes - 2);

      cbzip2.setStream(bis);
      int total = 0;
      int nread;
      try {
        while ((nread = cbzip2.read(ubuff)) != -1) {
          if (total + nread > obuff.length) {
            byte[] temp = obuff;
            obuff = new byte[temp.length * 2];
            System.arraycopy(temp, 0, obuff, 0, temp.length);
          }
          System.arraycopy(ubuff, 0, obuff, total, nread);
          total += nread;
        }
        out.write(obuff, 0, total);
        outputSize += total;
      } catch (BZip2ReadException ioe) {
        // skip corrupted blocks?
        log.warn("Nexrad2IOSP.uncompress ", ioe);
      }
      if (log.isDebugEnabled()) {
        log.debug("  unpacked " + total + " num bytes " + (total / 2432.0) + " records; output ends at " + outputSize);
      }
    }
  }
}
