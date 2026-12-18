/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests.featuretypes;

import examples.featuretypes.GridDatasetsTutorial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.ft.NoFactoryFoundException;

import java.io.FileNotFoundException;
import java.io.IOException;

public class TestGridDatasetsTutorial {

  @Test
  public void testGridDatasetFormat() {
    // test open success
    Assertions.assertThrows(NoFactoryFoundException.class, () -> {
      GridDatasetsTutorial.gridDatasetFormat(null, "yourLocationAsString", null);
    });
  }

  @Test
  public void testGridFormat() {
    // test open success
    Assertions.assertThrows(FileNotFoundException.class, () -> {
      GridDatasetsTutorial.gridFormat("yourLocationAsString");
    });
  }

  @Test
  public void testUsingGridDataset() {
    // test open success
    Assertions.assertThrows(NullPointerException.class, () -> {
      GridDatasetsTutorial.usingGridDataset("yourLocationAsString", null);
    });
  }

  @Test
  public void testFindLatLonVal() {
    // test open success
    Assertions.assertThrows(FileNotFoundException.class, () -> {
      GridDatasetsTutorial.findLatLonVal("yourLocationAsString", null, 0, 0);
    });
  }

  @Test
  public void testReadingData() throws InvalidRangeException, IOException {
    // test open success
    Assertions.assertThrows(NullPointerException.class, () -> {
      GridDatasetsTutorial.readingData(null, 0, 0, 0, 0);
    });
  }

  @Test
  public void testCallMakeSubset() throws IOException {
    // test open success
    Assertions.assertThrows(NullPointerException.class, () -> {
      GridDatasetsTutorial.CallMakeSubset(null, null, null, null, null, null, null);
    });
  }

}
