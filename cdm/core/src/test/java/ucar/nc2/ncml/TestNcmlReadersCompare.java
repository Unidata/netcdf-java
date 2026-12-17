/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ncml;

import static org.junit.jupiter.api.Assertions.fail;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Formatter;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.nc2.Attribute;
import ucar.nc2.Variable;
import ucar.nc2.constants.CDM;
import ucar.nc2.constants._Coordinate;
import ucar.nc2.dataset.NetcdfDataset;
import ucar.nc2.internal.ncml.NcmlReader;
import ucar.nc2.util.CompareNetcdf2;
import ucar.nc2.util.CompareNetcdf2.ObjFilter;
import ucar.unidata.util.test.TestDir;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/** Compare NcmlReader and NcmlReaderNew */
public class TestNcmlReadersCompare {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static Collection<Object[]> getTestParameters() {
    Collection<Object[]> filenames = new ArrayList<>();
    try {
      TestDir.actOnAllParameterized(TestNcmlRead.topDir, new NcmlFilter(), filenames, true);
    } catch (IOException e) {
      filenames.add(new Object[] {e.getMessage()});
    }
    return filenames;
  }

  private String ncmlLocation;

  

  @ParameterizedTest(name = "{0}")
  @MethodSource("getTestParameters")
  public void compareReaders(String filename) {
    this.ncmlLocation = "file:" + filename;
    logger.info("TestNcmlReaders on {}%n", ncmlLocation);
    System.out.printf("Compare %s%n", ncmlLocation);
    try (NetcdfDataset org = NcMLReader.readNcML(ncmlLocation, null)) {
      try (NetcdfDataset withBuilder = NcmlReader.readNcml(ncmlLocation, null, null).build()) {
        Formatter f = new Formatter();
        CompareNetcdf2 compare = new CompareNetcdf2(f, false, false, true);
        if (!compare.compare(org, withBuilder, new CoordsObjFilter())) {
          System.out.printf("Compare %s%n%s%n", ncmlLocation, f);
          fail();
        }
      }
    } catch (IOException e) {
      fail();
    }
  }

  private static class NcmlFilter implements FileFilter {

    @Override
    public boolean accept(File pathname) {
      String name = pathname.getName();
      // Made to fail, so skip
      if (name.contains("aggExistingInequivalentCals.xml"))
        return false;
      // NcMLReader does not change variable to type int, so fails.
      if (name.contains("aggSynthetic.xml"))
        return false;
      // Simulates a TDS datasetScan using NcML and does not fully define a dataset.
      if (name.contains("modifyNestedGroups.xml"))
        return false;
      // Bug in old reader
      if (name.contains("testStandaloneNoEnhance.ncml"))
        return false;
      // Bug in old reader: an aggregation of pre-enhanced datasets that is read without enhancement applies
      // the enhancements of the members a second time, see TestEnhance.
      if (name.contains("aggMemberEnhanced.ncml"))
        return false;
      if (name.contains("AggFmrc"))
        return false; // not implemented
      if (name.endsWith("ml"))
        return true; // .xml or .ncml
      return false;
    }
  }

  public static class CoordsObjFilter implements ObjFilter {
    @Override
    public boolean attCheckOk(Variable v, Attribute att) {
      return !att.getShortName().equals(_Coordinate._CoordSysBuilder) && !att.getShortName().equals(CDM.NCPROPERTIES);
    }

    // override att comparision if needed
    public boolean attsAreEqual(Attribute att1, Attribute att2) {
      if (att1.getShortName().equalsIgnoreCase(CDM.UNITS) && att2.getShortName().equalsIgnoreCase(CDM.UNITS)) {
        return att1.getStringValue().equals(att2.getStringValue());
      }
      return att1.equals(att2);
    }

  }

}

