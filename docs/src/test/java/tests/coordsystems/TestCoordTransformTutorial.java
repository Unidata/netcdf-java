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
