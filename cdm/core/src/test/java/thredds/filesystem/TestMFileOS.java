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

public class TestMFileOS {

  @TempDir
  public static File tempFolder;

  @Nested
  @TestInstance(TestInstance.Lifecycle.PER_CLASS)
  class TestMFileOSParameterized {

    public List<Integer> getTestParameters() {
      return Arrays.asList(0, 1, 60000, 100000);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getTestParameters")
    public void shouldWriteFileToStream(int expectedSize) throws IOException {
      final File file = createTemporaryFile(expectedSize);
      final MFileOS mFile = new MFileOS(file);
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
      final MFileOS mFile = new MFileOS(file);
      final long length = mFile.getLength();
      assertThat(length).isEqualTo(expectedSize);

      final int offset = 42;
      final int maxBytes = 100;

      final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      mFile.writeToStream(outputStream, offset, maxBytes);

      final int startPosition = Math.min(offset, expectedSize);
      final int endPosition = Math.min(offset + maxBytes, expectedSize);

      assertThat(outputStream.size()).isEqualTo(Math.max(0, endPosition - startPosition));

      final byte[] partialFile = Arrays.copyOfRange(Files.readAllBytes(file.toPath()), startPosition, endPosition);
      assertThat(outputStream.toByteArray()).isEqualTo(partialFile);
    }
  }

  @Nested
  class TestMFileOSNonParameterized {
    @Test
    public void shouldReturnTrueForExistingFile() throws IOException {
      final MFileOS mFile = new MFileOS(createTemporaryFile(0));
      assertThat(mFile.exists()).isEqualTo(true);
    }

    @Test
    public void shouldReturnFalseForNonExistingFile() {
      final MFileOS mFile = new MFileOS("NotARealFile");
      assertThat(mFile.exists()).isEqualTo(false);
    }

    @Test
    public void shouldGetInputStream() throws IOException {
      final MFileOS mFile = new MFileOS(createTemporaryFile(1));
      try (final InputStream inputStream = mFile.getInputStream()) {
        assertThat(inputStream.read()).isNotEqualTo(-1);
      }
    }

    @Test
    public void shouldGetChildMFile() {
      final MFileOS mFile = new MFileOS(new File(tempFolder, "testFile"));
      final MFileOS newMFile = mFile.getChild("newFile");
      assertThat(newMFile.getName()).isEqualTo("newFile");
      assertThat(newMFile.getParent().getPath()).isEqualTo(mFile.getPath());
      assertThat(newMFile.getPath()).isEqualTo(Paths.get(mFile.getPath(), "newFile").toString());
    }

    @Test
    public void shouldGetRelativePath() {
      final MFileOS mFile = new MFileOS("/an/absolute/path/a/");
      final MFileOS mFile2 = new MFileOS("/an/absolute/path/foo/bar/");
      assertThat(mFile.relativize(mFile2)).isEqualTo("../foo/bar");
      assertThat(mFile2.relativize(mFile)).isEqualTo("../../a");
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
