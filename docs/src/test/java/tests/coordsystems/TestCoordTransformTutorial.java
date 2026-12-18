/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests.coordsystems;

import examples.coordsystems.coordTransformTutorial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


public class TestCoordTransformTutorial {


  @Test
  public void testRegisterTransform() {
    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      coordTransformTutorial.registerTransform();
    });
  }

  @Test
  public void testProjectionEx() {
    coordTransformTutorial.projectionEx();
  }


  @Test
  public void testVertTransEx() {
    coordTransformTutorial.vertTransEx();
  }


  @Test
  public void testVertTransClass() {
    coordTransformTutorial.vertTransClass();
  }
}
