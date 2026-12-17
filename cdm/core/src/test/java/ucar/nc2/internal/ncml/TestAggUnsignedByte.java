/*
 * Copyright (c) 1998-2020 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

/*
 * (c) 1998-2017 University Corporation for Atmospheric Research/Unidata
 */
package ucar.nc2.internal.ncml;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.Section;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;
import ucar.nc2.ncml.TestNcmlRead;

/** Test AggExisting with Unsigned Byte */

public class TestAggUnsignedByte {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private final String AGG_FILENAME = "aggUbyte.ncml";
  private final String UBYTE_VAR_NAME = "ir_anvil_detection";

  private NetcdfFile ncfile;
  private Variable v;

  @BeforeEach
  public void prepAggDataset() {
    String filename = "file:./" + TestNcmlRead.topDir + AGG_FILENAME;
    try {
      ncfile = NcmlReader.readNcml(filename, null, null).build();
      v = ncfile.findVariable(UBYTE_VAR_NAME);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  /**
   * Test reading entire unsigned variable
   *
   * @throws IOException
   */
  @Test
  public void testIsUnsignedRead() throws IOException {
    // this worked as of 4.6.7, so no bug here...
    // assert v.isUnsigned();

    Array data = v.read();
    // this is the failure for https://github.com/Unidata/thredds/issues/695
    assert data.isUnsigned();
  }

  /**
   * Test reading a section of data from an unsigned variable
   * 
   * @throws IOException
   * @throws InvalidRangeException
   */
  @Test
  public void testIsUnsignedReadSection() throws IOException, InvalidRangeException {
    // this worked as of 4.6.7, so no bug here...
    // assert v.isUnsigned();

    int[] shape = new int[] {1, 10, 20};
    Section section = new Section(shape);
    Array data = v.read(section);
    // this is the failure for https://github.com/Unidata/thredds/issues/695
    assert data.isUnsigned();
  }

  /**
   * close out agg dataset when tests are finished
   */
  @AfterEach
  public void closeAggDataset() {
    try {
      ncfile.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
