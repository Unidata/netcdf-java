/*
 * Copyright (c) 2022-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package thredds.filesystem;

import static com.google.common.truth.Truth.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class TestMFileOS7 {

  @TempDir
  public static File tempFolder;

  @Nested
  @TestInstance(TestInstance.Lifecycle.PER_CLASS)
  class TestMFileOS7Parameterized {

    public List<Integer> getTestParameters() {
      return Arrays.asList(0, 1, 60000, 100000);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getTestParameters")
    public void shouldWriteFileToStream(int expectedSize) throws IOException {
      final File file = createTemporaryFile(expectedSize);
      final MFileOS7 mFile = new MFileOS7(file.toPath());
      final long length = mFile.getLength();
      assertThat(length).isEqualTo(expectedSize);

      final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      mFile.writeToStream(outputStream);
      assertThat(outputStream.size()).isEqualTo(expectedSize);
      assertThat(outputStream.toByteArray()).isEqualTo(Files.readAllBytes(file.toPath()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getTestParameters")
    public void shouldWritePartialFileToStream(int expectedSize) throws IOException {
      final File file = createTemporaryFile(expectedSize);
      final MFileOS7 mFile = new MFileOS7(file.toPath());
      final long length = mFile.getLength();
      assertThat(length).isEqualTo(expectedSize);

      final long[][] testCases = {{0, 0}, {10, 10}, {0, length}, {0, 100}, {42, 100}};

      for (long[] testCase : testCases) {
        final long offset = testCase[0];
        final long maxBytes = testCase[1];

        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        mFile.writeToStream(outputStream, offset, maxBytes);

        final long startPosition = Math.min(offset, expectedSize);
        final long endPosition = Math.min(offset + maxBytes, expectedSize);

        assertThat(outputStream.size()).isEqualTo(Math.max(0, endPosition - startPosition));

        final byte[] partialFile =
            Arrays.copyOfRange(Files.readAllBytes(file.toPath()), (int) startPosition, (int) endPosition);
        assertThat(outputStream.toByteArray()).isEqualTo(partialFile);
      }
    }
  }

  @Nested
  class TestMFileOS7NonParameterized {
    @Test
    public void shouldReturnTrueForExistingFile() throws IOException {
      final File file = createTemporaryFile(0);
      final MFileOS7 mFile = new MFileOS7(file.toPath());
      assertThat(mFile.exists()).isEqualTo(true);
    }

    @Test
    public void shouldReturnFalseForNonExistingFile() {
      final MFileOS7 mFile = new MFileOS7(Paths.get("NotARealFile"), null);
      assertThat(mFile.exists()).isEqualTo(false);
    }

    @Test
    public void shouldGetInputStream() throws IOException {
      final File file = createTemporaryFile(1);
      final MFileOS7 mFile = new MFileOS7(file.toPath());
      try (final InputStream inputStream = mFile.getInputStream()) {
        assertThat(inputStream.read()).isNotEqualTo(-1);
      }
    }

    @Test
    public void shouldGetRelativePath() throws IOException {
      final MFileOS7 mFile = new MFileOS7(Paths.get("/an/absolute/path"), null);
      final MFileOS7 mFile2 = new MFileOS7(Paths.get("/an/absolute/path/foo"), null);
      assertThat(mFile.relativize(mFile2)).isEqualTo("foo");
      assertThat(mFile2.relativize(mFile)).isEqualTo("..");
    }
  }

  private static File createTemporaryFile(int size) throws IOException {
    final File tempFile = File.createTempFile("temp", null, tempFolder);

    byte[] bytes = new byte[size];
    new Random().nextBytes(bytes);
    Files.write(tempFile.toPath(), bytes);

    return tempFile;
  }
}
