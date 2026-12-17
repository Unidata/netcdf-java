/*
 * Copyright (c) 1998-2018 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.DataType;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.dataset.NetcdfDatasets;
import ucar.unidata.util.test.TestDir;
import java.io.IOException;
import java.io.StringReader;
import java.lang.invoke.MethodHandles;

/** Test Unsigned values and attributes in NcML works correctly */
public class TestUnsigned {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @Test
  public void testSigned() throws IOException {
    try (NetcdfFile ncfile = NetcdfDatasets.openDataset(TestDir.cdmLocalTestDataDir + "testWrite.nc")) {
      Variable v = ncfile.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertFalse(v.getDataType().isUnsigned());
      Assertions.assertEquals(DataType.BYTE, v.getDataType());

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        byte b = data.nextByte();
        if (b < 0)
          hasSigned = true;
      }
      assert hasSigned;
    }
  }

  @Test
  public void testUnsigned() throws IOException {
    try (NetcdfFile ncfile = NetcdfDatasets.openDataset(TestDir.cdmLocalTestDataDir + "testUnsignedByte.ncml")) {
      Variable v = ncfile.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertEquals(DataType.FLOAT, v.getDataType()); // has float scale_factor

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        float b = data.nextFloat();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testUnsignedWrap() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='All' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" //
        + "  <variable name='bvar' shape='lat' type='byte'>\n"//
        + "    <attribute name='_Unsigned' value='true' />\n" //
        + "    <attribute name='scale_factor' type='float' value='2.0' />\n" //
        + "   </variable>\n" //
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Variable v = ncd.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertEquals(DataType.FLOAT, v.getDataType());

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        float b = data.nextFloat();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testVarWithUnsignedAttribute() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='All' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" //
        + "  <variable name='bvar' shape='lat' type='byte'>\n" //
        + "    <attribute name='_Unsigned' value='true' />\n" //
        + "   </variable>\n" //
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Variable v = ncd.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertEquals(DataType.USHORT, v.getDataType());

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        float b = data.nextFloat();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testVarWithUnsignedTypeNotEnhanced() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" //
        + "  <variable name='bvar' shape='lat' type='ubyte'/>" //
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Variable v = ncd.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertEquals(DataType.UBYTE, v.getDataType());

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        float b = data.nextFloat();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertTrue(hasSigned);
    }
  }

  @Test
  public void testVarWithUnsignedTypeEnhanced() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='true' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" //
        + "  <variable name='bvar' shape='lat' type='ubyte'/>" //
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Variable v = ncd.findVariable("bvar");
      Assertions.assertNotNull(v);
      Assertions.assertEquals(DataType.USHORT, v.getDataType());

      boolean hasSigned = false;
      Array data = v.read();
      while (data.hasNext()) {
        float b = data.nextFloat();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testAttWithUnsignedType() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='All' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" //
        + "  <attribute name='gatt' type='ubyte'>1 0 -1</attribute>" //
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Attribute att = ncd.findGlobalAttribute("gatt");
      Assertions.assertNotNull(att);
      Assertions.assertEquals(DataType.UBYTE, att.getDataType());

      Assertions.assertEquals(3, att.getLength());
      Array gattValues = att.getValues();

      boolean hasSigned = false;
      while (gattValues.hasNext()) {
        short b = gattValues.nextShort();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testAttWithUnsignedAtt() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='All' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n"
        + "  <attribute name='gatt' type='byte' isUnsigned='true'>1 0 -1</attribute>" + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Attribute att = ncd.findGlobalAttribute("gatt");
      Assertions.assertNotNull(att);
      Assertions.assertEquals(DataType.UBYTE, att.getDataType());

      Assertions.assertEquals(3, att.getLength());
      Array gattValues = att.getValues();

      boolean hasSigned = false;
      while (gattValues.hasNext()) {
        short b = gattValues.nextShort();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }

  @Test
  public void testAttWithUnsignedType2() throws IOException {
    String ncml = "<?xml version='1.0' encoding='UTF-8'?>\n"
        + "<netcdf xmlns='http://www.unidata.ucar.edu/namespaces/netcdf/ncml-2.2' enhance='All' location='"
        + TestDir.cdmLocalTestDataDir + "testWrite.nc'>\n" + "  <attribute name='gatt' type='ubyte' value='1 0 -1' />"
        + "</netcdf>";

    try (NetcdfDataset ncd = NetcdfDatasets.openNcmlDataset(new StringReader(ncml), null, null)) {
      Attribute att = ncd.findGlobalAttribute("gatt");
      Assertions.assertNotNull(att);
      Assertions.assertEquals(DataType.UBYTE, att.getDataType());

      Assertions.assertEquals(3, att.getLength());
      Array gattValues = att.getValues();

      boolean hasSigned = false;
      while (gattValues.hasNext()) {
        short b = gattValues.nextShort();
        if (b < 0)
          hasSigned = true;
      }
      Assertions.assertFalse(hasSigned);
    }
  }
}
