/*
 * Copyright (c) 1998-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package thredds.client.catalog;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import thredds.client.catalog.tools.CatalogXmlWriter;
import java.io.*;
import java.lang.invoke.MethodHandles;
import java.util.Iterator;
import java.util.List;

import java.io.File;

public class TestWrite {
  private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  @TempDir
  public File tempFolder;
  static boolean debugCompare = true, debugCompareList = true;

  @Test
  public void testWrite1() throws IOException {
    String filename = "test1.xml";
    Catalog cat = ClientCatalogUtil.open(filename);
    assert cat != null;

    File tmpFile = File.createTempFile("temp", null, tempFolder);
    System.out.println(" output filename= " + tmpFile.getPath());

    try {
      OutputStream out = new BufferedOutputStream(new FileOutputStream(tmpFile));
      CatalogXmlWriter writer = new CatalogXmlWriter();
      writer.writeXML(cat, out);
      out.close();
    } catch (IOException ioe) {
      ioe.printStackTrace();
      assert false;
    }

    // read it back in
    Catalog catR = ClientCatalogUtil.open("file:" + tmpFile.getPath());
    assert catR != null;

    compare(cat, catR);
  }

  private void compare(Catalog cat, Catalog catR) {
    List<Dataset> datasets = cat.getDatasetsLocal();
    List<Dataset> datasetsR = catR.getDatasetsLocal();

    Assertions.assertEquals(datasets.size(), datasetsR.size(), "different number of datasets");

    int n = Math.min(datasets.size(), datasetsR.size());
    for (int i = 0; i < n; i++) {
      compareDatasets(datasets.get(i), datasetsR.get(i));
    }
  }

  private void compareDatasets(Dataset d, Dataset dR) {
    if (debugCompare)
      System.out.println(" compare datasets (" + d.getName() + ") and (" + dR.getName() + ")");
    compareList(d.getDocumentation(), dR.getDocumentation());
    compareList(d.getAccess(), dR.getAccess());
    // compareList( d.getMetadataOther(), dR.getMetadataOther());
    compareListVariables(d.getVariables(), dR.getVariables());
    compareListVariables(dR.getVariables(), d.getVariables());

    List<Dataset> datasets = d.getDatasets();
    List<Dataset> datasetsR = dR.getDatasets();

    for (int i = 0; i < datasets.size(); i++) {
      compareDatasets(datasets.get(i), datasetsR.get(i));
    }

  }

  private void compareList(List d, List dR) {
    boolean ok = true;
    Iterator iter = d.iterator();
    while (iter.hasNext()) {
      Object item = iter.next();
      int index = dR.indexOf(item);
      if (index < 0) {
        System.out.println("   cant find " + item.getClass().getName() + " " + item + " in output ");
        ok = false;
      } else if (debugCompareList)
        System.out.println("   item ok = (" + item + ")");
    }

    iter = dR.iterator();
    while (iter.hasNext()) {
      Object item = iter.next();
      int index = d.indexOf(item);
      if (index < 0) {
        System.out.println("   cant find " + item.getClass().getName() + " " + item + " in input ");
        ok = false;
      } else if (debugCompareList)
        System.out.println("   itemR ok = (" + item + ")");
    }

    assert ok;
  }

  private void compareListVariables(List<ThreddsMetadata.VariableGroup> d, List<ThreddsMetadata.VariableGroup> dR) {
    boolean ok = true;
    for (ThreddsMetadata.VariableGroup item : d) {
      int index = dR.indexOf(item);
      if (index < 0) {
        System.out.println("   cant find " + item.getClass().getName() + " " + item + " in output ");
        ok = false;
      } else if (debugCompareList) {
        ThreddsMetadata.VariableGroup item2 = dR.get(index);
        System.out.println("   Variables ok = (" + item + ") == (" + item2 + ")");
      }
    }

    assert ok;
  }

}
