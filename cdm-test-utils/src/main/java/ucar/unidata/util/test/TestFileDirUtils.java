/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.unidata.util.test;

import org.junit.jupiter.api.Assertions;
import java.io.File;
import java.io.IOException;

/**
 * Static utilities for testing
 *
 * @author edavis
 * @since Apr 19, 2007 10:11:24 PM
 */
public class TestFileDirUtils {
  private TestFileDirUtils() {}

  /**
   * In the given parent directory, add a subdirectory. Fail if the parent
   * directory doesn't exist or isn't a directory or the new directory
   * already exists.
   *
   * @param parentDir the already existing parent directory.
   * @param dirName the directory path to create
   * @return the java.io.File that represents the created directory.
   */
  public static File addDirectory(File parentDir, String dirName) {
    return addDirectory(parentDir, dirName, -1);
  }

  public static File addDirectory(File parentDir, String dirName, long lastModTime) {
    // Check that the parent directory already exists and is a directory.
    Assertions.assertTrue(parentDir.exists(), "Parent file does not exist <" + parentDir.getPath() + ">.");
    Assertions.assertTrue(parentDir.isDirectory(), "Parent file not a directory <" + parentDir.getPath() + ">.");

    File newDir = new File(parentDir, dirName);

    Assertions.assertFalse(newDir.exists(), "New directory already exists [" + newDir.getPath() + "].");

    // Create the new directory (including any necessary but nonexistent parent directories).
    Assertions.assertTrue(newDir.mkdirs(), "Failed to create the new directory [" + newDir.getAbsolutePath() + "].");

    if (lastModTime > 0)
      Assertions.assertTrue(newDir.setLastModified(lastModTime),
          "Failed to set lastModified time on directory [" + newDir.getPath() + "].");

    return newDir;
  }

  /**
   * Add a file directly in the given parent directory. Fail if the parent
   * directory doesn't exist or isn't a directory or if the new file
   * already exists.
   *
   * @param parentDir the already existing parent directory.
   * @param fileName the name of the file to create (may not contain multiple path segments).
   * @return the java.io.File that represents the created file.
   */
  public static File addFile(File parentDir, String fileName) {
    return addFile(parentDir, fileName, -1);
  }

  public static File addFile(File parentDir, String fileName, long lastModTime) {
    // Check that the parent directory already exists and is a directory.
    Assertions.assertTrue(parentDir.exists(), "Parent file does not exist <" + parentDir.getPath() + ">.");
    Assertions.assertTrue(parentDir.isDirectory(), "Parent file not a directory <" + parentDir.getPath() + ">.");

    File newFile = new File(parentDir, fileName);

    Assertions.assertFalse(newFile.exists(), "New file [" + newFile.getAbsolutePath() + "] already exists.");

    // Make sure the new file is directly contained in the parent directory, not a subdirectory.
    Assertions.assertEquals(newFile.getParentFile(), parentDir,
        "Multiple levels not allowed in file name <" + fileName + ">.");

    try {
      Assertions.assertTrue(newFile.createNewFile(), "Failed to create new file [" + newFile.getAbsolutePath() + "].");
    } catch (IOException e) {
      Assertions.fail("Failed to create new file <" + newFile.getAbsolutePath() + ">: " + e.getMessage());
    }
    if (lastModTime > 0)
      Assertions.assertTrue(newFile.setLastModified(lastModTime),
          "Failed to set lastModified time on file [" + newFile.getPath() + "].");

    return newFile;
  }
}
