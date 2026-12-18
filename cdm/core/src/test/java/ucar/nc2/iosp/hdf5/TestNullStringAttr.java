/*
 * Copyright (c) 2021-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.nc2.iosp.hdf5;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import ucar.nc2.Attribute;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;
import ucar.unidata.util.test.TestDir;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;

import static com.google.common.truth.Truth.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Test String Attributes */
public class TestNullStringAttr {

  private static NetcdfFile ncfOld, ncfNew;
  private static final String testFile = TestDir.cdmLocalTestDataDir + "hdf5/string_attrs.nc4";

  private NetcdfFile ncf;



  public static Collection<?> netcdfFileObjects() throws IOException {
    ncfOld = NetcdfFile.open(testFile);
    ncfNew = NetcdfFiles.open(testFile);
    return Arrays.asList(new Object[][] {{"Old API", ncfOld}, {"New API", ncfNew},});
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("netcdfFileObjects")
  public void testNullStringGlobalAttr(String apiType, NetcdfFile ncf) {
    this.ncf = ncf;
    Attribute attr = ncf.findGlobalAttribute("NULL_STR_GATTR");
    assertThat(attr).isNotNull();
    String value = attr.getStringValue();
    assertThat(value).isNotNull();
    assertThat(value).isNotEmpty();
    assertThat(value).isNotEqualTo("");
    assertThat(value).isEqualTo("NIL");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("netcdfFileObjects")
  public void testEmptyStringGlobalAttr(String apiType, NetcdfFile ncf) {
    this.ncf = ncf;
    Attribute attr = ncf.findGlobalAttribute("EMPTY_STR_GATTR");
    assertThat(attr).isNotNull();
    String value = attr.getStringValue();
    assertThat(value).isNotNull();
    assertThat(value).isEmpty();
    assertThat(value).isEqualTo("");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("netcdfFileObjects")
  public void testNullStringAttr(String apiType, NetcdfFile ncf) {
    this.ncf = ncf;
    Variable testVar = ncf.findVariable("/var");
    assert null != testVar;
    Attribute attr = testVar.findAttribute("NULL_STR_ATTR");
    assertThat(attr).isNotNull();
    String value = attr.getStringValue();
    assertThat(value).isNotNull();
    assertThat(value).isNotEmpty();
    assertThat(value).isNotEqualTo("");
    assertThat(value).isEqualTo("NIL");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("netcdfFileObjects")
  public void testEmptyStringAttr(String apiType, NetcdfFile ncf) {
    this.ncf = ncf;
    Variable testVar = ncf.findVariable("/var");
    assert null != testVar;
    Attribute attr = testVar.findAttribute("EMPTY_STR_ATTR");
    assertThat(attr).isNotNull();
    String value = attr.getStringValue();
    assertThat(value).isNotNull();
    assertThat(value).isEmpty();
    assertThat(value).isEqualTo("");
  }

  @AfterAll
  public static void closeFile() throws IOException {
    ncfOld.close();
    ncfNew.close();
  }
}
