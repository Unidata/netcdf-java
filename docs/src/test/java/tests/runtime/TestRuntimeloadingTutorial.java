/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests.runtime;

import examples.runtime.runtimeloadingTutorial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.IOException;

public class TestRuntimeloadingTutorial {

  @Test
  public void testRegisterIOSP() {
    Assertions.assertThrows(ClassNotFoundException.class, () -> {
      runtimeloadingTutorial.registerIOSP("");
    });
  }

  @Test
  public void testRegisterCoordSystemBuilder() throws ClassNotFoundException {
    runtimeloadingTutorial.registerCoordSystemBuilder("", null);
  }

  @Test
  public void testRegisterCoordTransBuilder() throws ClassNotFoundException {
    Assertions.assertThrows(ClassNotFoundException.class, () -> {
      runtimeloadingTutorial.registerCoordTransBuilder("", "");
    });
  }

  @Test
  public void testRegisterFeatureDatasetFactory() {
    runtimeloadingTutorial.registerFeatureDatasetFactory(null, "");
  }

  @Test
  public void testRegisterGRIBTable() {
    runtimeloadingTutorial.registerGRIBTable(0, 0, 0, "");
  }

  @Test
  public void testRegisterGRIBLookupTable() throws IOException {
    Assertions.assertThrows(NumberFormatException.class, () -> {
      runtimeloadingTutorial.registerGRIBLookupTable("");
    });
  }

  @Test
  public void testRegisterBUFRTable() throws IOException {
    Assertions.assertThrows(FileNotFoundException.class, () -> {
      runtimeloadingTutorial.registerBUFRTable("");
    });
  }

  @Test
  public void testPassConfigurationToCDM() throws IOException {
    Assertions.assertThrows(FileNotFoundException.class, () -> {
      runtimeloadingTutorial.passConfigurationToCDM("");
    });
  }

  @Test
  public void testPassConfigurationToolsUI() {
    Assertions.assertThrows(NullPointerException.class, () -> {
      runtimeloadingTutorial.passConfigurationToolsUI();
    });
  }
}
