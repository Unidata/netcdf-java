/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.unidata.geoloc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.invoke.MethodHandles;
import java.util.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Test ncml value element in the JUnit framework. */
public class TestProjRect {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private double x1, x2, y1, y2;
  private ProjectionRect projectionRect;

  public static Collection projectionRectsInits() {
    Object[][] data = new Object[][] {{-1, -1, 1, 1}, {1, 1, -1, -1}, {-1, 1, 1, -1}, {1, -1, -1, 1}};
    return Arrays.asList(data);
  }

  

  public void setUp() {
    this.projectionRect = new ProjectionRect(x1, y1, x2, y2);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetX(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the x value for the upper left corner
    double getX = projectionRect.getX();
    double getMinX = projectionRect.getMinX();
    double getMaxX = projectionRect.getMaxX();

    assertEquals(getX, getMinX, 0);
    assertNotEquals(getX, getMaxX);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetY(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the y value for the upper left corner
    double getY = projectionRect.getY();
    double getMinY = projectionRect.getMinY();
    double getMaxY = projectionRect.getMaxY();

    assertNotEquals(getY, getMaxY);
    assertEquals(getY, getMinY, 0);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetWidth1(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the y value for the upper left corner
    double minX = projectionRect.getMinX();
    double maxX = projectionRect.getMaxX();
    double testWidth = maxX - minX;
    double width = projectionRect.getWidth();
    assertEquals(testWidth, width, 0);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetHeight1(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the y value for the upper left corner
    double minY = projectionRect.getMinY();
    double maxY = projectionRect.getMaxY();
    double testHeight = maxY - minY;
    double height = projectionRect.getHeight();
    assertEquals(testHeight, height, 0);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetWidth2(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the y value for the upper left corner
    double minX = projectionRect.getX();
    double maxX = projectionRect.getMaxX();
    double testWidth = maxX - minX;
    double width = projectionRect.getWidth();
    assertEquals(testWidth, width, 0);

  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetHeight2(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // getX() should give the y value for the upper left corner
    double minY = projectionRect.getY();
    double maxY = projectionRect.getMaxY();
    double testHeight = maxY - minY;
    double height = projectionRect.getHeight();
    assertEquals(testHeight, height, 0);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetLowerLeftPoint(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    ProjectionPoint getllp = projectionRect.getLowerLeftPoint();
    double llx = projectionRect.getMinX();
    double lly = projectionRect.getMinY();
    double urx = projectionRect.getMaxX();
    double ury = projectionRect.getMaxY();

    assertEquals(llx, getllp.getX(), 0);
    assertEquals(lly, getllp.getY(), 0);
    assertNotEquals(urx, getllp.getX());
    assertNotEquals(ury, getllp.getY());
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testGetUpperRightPoint(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    ProjectionPoint geturp = projectionRect.getUpperRightPoint();

    double llx = projectionRect.getMinX();
    double lly = projectionRect.getMinY();
    double urx = projectionRect.getMaxX();
    double ury = projectionRect.getMaxY();

    assertEquals(urx, geturp.getX(), 0);
    assertEquals(ury, geturp.getY(), 0);
    assertNotEquals(llx, geturp.getX());
    assertNotEquals(lly, geturp.getY());
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testSetX(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();

    double x = projectionRect.getX();
    double newX2 = x * x + 1d;
    projectionRect.setX(newX2);

    assertEquals(newX2, projectionRect.getX(), 0);
    assertEquals(newX2, projectionRect.getMinX(), 0);
    assertNotEquals(x, newX2);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testSetY(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();

    double y = projectionRect.getY();
    double newY2 = y * y + 1d;
    projectionRect.setY(newY2);

    assertEquals(newY2, projectionRect.getY(), 0);
    assertEquals(newY2, projectionRect.getMinY(), 0);
    assertNotEquals(y, newY2);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testSetWidth(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();

    double width = projectionRect.getWidth();
    double width2 = width + 10d;
    projectionRect.setWidth(width2);

    assertEquals(width2, projectionRect.getWidth(), 0);
    assertNotEquals(width, width2);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testSetHeight(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();

    double height = projectionRect.getHeight();
    double height2 = height + 10d;
    projectionRect.setHeight(height2);

    assertEquals(height2, projectionRect.getHeight(), 0);
    assertNotEquals(height, height2);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testContainsPoint(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // contains the center point? -> YES
    assert (projectionRect.contains(ProjectionPoint.create(projectionRect.getCenterX(), projectionRect.getCenterY())));
    // contains a point outside the rectangle? -> NO
    assert (!projectionRect.contains(ProjectionPoint.create((projectionRect.getMinX() - projectionRect.getWidth()),
        (projectionRect.getMinY() - projectionRect.getHeight()))));
    assert (!projectionRect.contains(ProjectionPoint.create((projectionRect.getMaxX() + projectionRect.getWidth()),
        (projectionRect.getMaxY() + projectionRect.getHeight()))));
    // contains a point on the rectangle border -> YES
    assert (projectionRect.contains(projectionRect.getMinPoint()));
  }

  private ProjectionRect scaleShiftRect(double scaleFactor, double deltaX, double deltaY) {
    // quick and dirty method to scale and shift a rectangle, based on projectionRect
    double centerX = projectionRect.getCenterX();
    double centerY = projectionRect.getCenterY();
    double width = projectionRect.getWidth();
    double height = projectionRect.getHeight();

    double testMinX = (centerX + deltaX) - scaleFactor * (width / 2);
    double testMinY = (centerY + deltaY) - scaleFactor * (height / 2);

    return new ProjectionRect(ProjectionPoint.create(testMinX, testMinY), scaleFactor * width, scaleFactor * height);
  }

  @ParameterizedTest(name = "[{0}, {1}, {2}, {3}]")
  @MethodSource("projectionRectsInits")
  public void testContainsRect(double x1, double y1, double x2, double y2) {
    this.x1 = x1;
      this.x2 = x2;
      this.y1 = y1;
      this.y2 = y2;
      setUp();
    // contains a bigger rect? -> NO
    assert (!projectionRect.contains(scaleShiftRect(2.0, 0, 0)));
    // contains a smaller rect? -> YES
    assert (projectionRect.contains(scaleShiftRect(0.5, 0, 0)));
    // contains the same rect? -> YES
    assert (projectionRect.contains(scaleShiftRect(1.0, 0, 0)));

    // contains a bigger rect, offset by 0.1? -> NO
    assert (!projectionRect.contains(scaleShiftRect(2.0, 0.1, 0.1)));
    // contains a smaller rect, offset by 0.1? -> YES
    assert (projectionRect.contains(scaleShiftRect(0.5, 0.1, 0.1)));
    // contain the same rect, offset by 0.1? -> NO
    assert (!projectionRect.contains(scaleShiftRect(1.0, 0.1, 0.1)));

  }
}
