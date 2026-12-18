/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft2.simpgeometry;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static ucar.nc2.ft2.simpgeometry.GeometryType.LINE;
import static ucar.nc2.ft2.simpgeometry.GeometryType.POINT;
import static ucar.nc2.ft2.simpgeometry.GeometryType.POLYGON;
import java.io.IOException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ucar.ma2.DataType;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.AttributeContainer;
import ucar.nc2.AttributeContainerMutable;
import ucar.nc2.ft2.simpgeometry.adapter.SimpleGeometryCS;

public class TestSimpleGeometryFeature {

  private String name = "name";
  private DataType dt;
  private AttributeContainer att = new AttributeContainerMutable("name");
  private String coordSysName = "coordsysname";
  private String units = "units";
  private String description = "desc";
  private Object user;
  private GeometryType geometry;

  @Test
  public void testSetCoordSysNull() {
    SimpleGeometryFeature cov =
        new SimpleGeometryFeature(name, dt, att, coordSysName, units, description, user, geometry);
    SimpleGeometryCS cs = mock(SimpleGeometryCS.class);
    cov.setCoordSys(cs);
    Assertions.assertThrows(RuntimeException.class, () -> cov.setCoordSys(cov.getCoordSys()));
  }

  @Test
  public void testReadPoint() throws IOException, InvalidRangeException {

    int index = 1;
    SimpleGeometryCS cs = mock(SimpleGeometryCS.class);

    Point point = mock(CFPoint.class);
    given(cs.getPoint(name, index)).willReturn(point);
    SimpleGeometryFeature cov = new SimpleGeometryFeature(name, dt, att, coordSysName, units, description, user, POINT);
    cov.setCoordSys(cs);
    Assertions.assertEquals(cov.readGeometry(index), cs.getPoint(name, index));
  }

  @Test
  public void testReadLine() throws IOException, InvalidRangeException {

    int index = 1;
    SimpleGeometryCS cs = mock(SimpleGeometryCS.class);

    Line line = mock(CFLine.class);
    given(cs.getLine(name, index)).willReturn(line);
    SimpleGeometryFeature cov = new SimpleGeometryFeature(name, dt, att, coordSysName, units, description, user, LINE);
    cov.setCoordSys(cs);
    Assertions.assertEquals(cov.readGeometry(index), cs.getLine(name, index));

  }

  @Test
  public void testReadPolygon() throws IOException, InvalidRangeException {

    int index = 1;
    SimpleGeometryCS cs = mock(SimpleGeometryCS.class);

    Polygon polygon = mock(CFPolygon.class);
    given(cs.getPolygon(name, index)).willReturn(polygon);
    SimpleGeometryFeature cov =
        new SimpleGeometryFeature(name, dt, att, coordSysName, units, description, user, POLYGON);
    cov.setCoordSys(cs);
    Assertions.assertEquals(cov.readGeometry(index), cs.getPolygon(name, index));

  }
}
