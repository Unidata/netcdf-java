/*
 * Copyright (c) 1998-2026 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.util.xml;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.constants.FeatureType;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import ucar.nc2.dataset.CoordSysBuilder;
import ucar.nc2.dataset.CoordTransBuilder;
import ucar.nc2.ft.FeatureDatasetFactoryManager;
import ucar.nc2.internal.xml.SafeXml;

/**
 * Read Runtime Configuration.
 * <p/>
 * 
 * <pre>
 * <runtimeConfig>
 * <ioServiceProvider  class="edu.univ.ny.stuff.FooFiles"/>
 * <coordSysBuilder convention="foo" class="test.Foo"/>
 * <coordTransBuilder name="atmos_ln_sigma_coordinates" type="vertical" class="my.stuff.atmosSigmaLog"/>
 * <typedDatasetFactory datatype="Point" class="gov.noaa.obscure.file.Flabulate"/>
 * </runtimeConfig>
 * </pre>
 *
 * @author caron
 */
public class RuntimeConfigParser {

  public static void read(InputStream is, StringBuilder errlog) throws IOException {

    Document doc;
    SAXBuilder saxBuilder = SafeXml.newSAXBuilder();
    try {
      doc = saxBuilder.build(is);
    } catch (JDOMException e) {
      throw new IOException(e.getMessage());
    }

    read(doc.getRootElement(), errlog);
  }

  public static void read(org.jdom2.Element root, StringBuilder errlog) {

    List children = root.getChildren();
    for (Object child : children) {
      Element elem = (Element) child;
      switch (elem.getName()) {
        case "ioServiceProvider": {
          String className = elem.getAttributeValue("class");
          errlog.append(String.format("Registering IOSP from NJ22CONFIG: class = '%s' \n", className));
          try {
            NetcdfFile.registerIOProvider(className);
            NetcdfFiles.registerIOProvider(className);
          } catch (ClassNotFoundException e) {
            errlog.append("IOServiceProvider class not found= " + className + "; check your classpath\n");
          } catch (Exception e) {
            errlog.append("IOServiceProvider " + className + " failed= " + e.getMessage() + "\n");
          }

          break;
        }
        case "coordSysBuilder": {
          String conventionName = elem.getAttributeValue("convention");
          String className = elem.getAttributeValue("class");

          try {
            CoordSysBuilder.registerConvention(conventionName, className);
          } catch (ClassNotFoundException e) {
            errlog.append("CoordSysBuilder class not found= " + className + "; check your classpath\n");
          } catch (Exception e) {
            errlog.append("CoordSysBuilder " + className + " failed= " + e.getMessage() + "\n");
          }

          break;
        }
        case "coordTransBuilder": {
          String transformName = elem.getAttributeValue("name");
          String className = elem.getAttributeValue("class");

          try {
            CoordTransBuilder.registerTransform(transformName, className);
          } catch (ClassNotFoundException e) {
            errlog.append("CoordTransBuilder class not found= " + className + "; check your classpath\n");
          } catch (Exception e) {
            errlog.append("CoordTransBuilder " + className + " failed= " + e.getMessage() + "\n");
          }

          break;
        }
        case "featureDatasetFactory": {
          String typeName = elem.getAttributeValue("featureType");
          String className = elem.getAttributeValue("class");
          FeatureType featureType = FeatureType.valueOf(typeName.toUpperCase());
          if (null == featureType) {
            errlog.append("FeatureDatasetFactory " + className + " unknown datatype= " + typeName + "\n");
            continue;
          }

          try {
            boolean ok = FeatureDatasetFactoryManager.registerFactory(featureType, className);
            if (!ok) {
              errlog.append("FeatureDatasetFactory " + className + " failed\n");
            }

          } catch (Exception e) {
            errlog.append("FeatureDatasetFactory " + className + " failed= " + e.getMessage() + "\n");
          }

          break;
        }
        case "gribParameterTable": {
          String editionS = elem.getAttributeValue("edition");
          String centerS = elem.getAttributeValue("center");
          String subcenterS = elem.getAttributeValue("subcenter");
          String versionS = elem.getAttributeValue("version");
          String filename = elem.getText();
          if ((centerS == null) || (versionS == null) || (filename == null)) {
            errlog.append("table element must center, version and filename attributes\n");
            continue;
          }

          // Grib1ParamTables.addParameterTable(int center, int subcenter, int tableVersion, String filename) {
          // use reflection to decouple from the grib package
          try {
            int center = Integer.parseInt(centerS);
            int subcenter = (subcenterS == null) ? -1 : Integer.parseInt(subcenterS);
            int version = Integer.parseInt(versionS);

            // ucar.nc2.grib.grib1.tables.Grib1ParamTables.addParameterTable(int center, int subcenter, int
            // tableVersion, String tableFilename)
            Class c =
                RuntimeConfigParser.class.getClassLoader().loadClass("ucar.nc2.grib.grib1.tables.Grib1ParamTables");
            Method m = c.getMethod("addParameterTable", int.class, int.class, int.class, String.class);
            m.invoke(null, center, subcenter, version, filename);

          } catch (Exception e) {
            e.printStackTrace();
          }

          String strictS = elem.getAttributeValue("strict");
          if (strictS != null) {
            boolean notStrict = strictS.equalsIgnoreCase("false");
            try {
              Class c = RuntimeConfigParser.class.getClassLoader().loadClass("ucar.grib.grib1.tables.Grib1ParamTables");
              Method m = c.getMethod("setStrict", boolean.class);
              m.invoke(null, !notStrict);

            } catch (Exception e) {
              e.printStackTrace();
            }

            continue;
          }

          break;
        }
        case "gribParameterTableLookup": {

          String editionS = elem.getAttributeValue("edition");
          String filename = elem.getText();

          // ucar.nc2.grib.grib1.tables.Grib1ParamTables.addParameterTableLookup(String lookupFilename)
          try {
            Class c =
                RuntimeConfigParser.class.getClassLoader().loadClass("ucar.nc2.grib.grib1.tables.Grib1ParamTables");
            Method m = c.getMethod("addParameterTableLookup", String.class);
            m.invoke(null, filename);

          } catch (Exception e) {
            e.printStackTrace();
          }

          break;
        }
        case "table": {
          String type = elem.getAttributeValue("type");
          String filename = elem.getAttributeValue("filename");
          if ((type == null) || (filename == null)) {
            errlog.append("table element must have both type and filename attributes\n");
            continue;
          }

          try {
            if (type.equalsIgnoreCase("GRIB1")) {
              // ucar.grib.grib1.GribPDSParamTable.addParameterUserLookup( filename);
              // use reflection instead to decouple from the grib package
              try {
                Class c = RuntimeConfigParser.class.getClassLoader().loadClass("ucar.grib.grib1.GribPDSParamTable");
                Method m = c.getMethod("addParameterUserLookup", String.class);
                m.invoke(null, filename);

              } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException
                  | IllegalAccessException e) {
                e.printStackTrace();
              }

            } else if (type.equalsIgnoreCase("GRIB2")) {
              // ucar.grib.grib2.ParameterTable.addParametersUser( filename);
              try {
                Class c = RuntimeConfigParser.class.getClassLoader().loadClass(" ucar.grib.grib2.ParameterTable");
                Method m = c.getMethod("addParametersUser", String.class);
                m.invoke(null, filename);

              } catch (Exception e) {
                e.printStackTrace();
              }

            } else {
              errlog.append("Unknown table type " + type + "\n");
              continue;
            }

          } catch (Exception e) {
            errlog.append("table read failed on  " + filename + " = " + e.getMessage() + "\n");
          }

          break;
        }
        case "bufrtable": {

          String filename = elem.getAttributeValue("filename");
          if (filename == null) {
            errlog.append("bufrtable must have filename attribute\n");
            continue;
          }

          // reflection is used to decouple optional jars
          Class bufrTablesClass;
          try {
            bufrTablesClass =
                RuntimeConfigParser.class.getClassLoader().loadClass("ucar.nc2.iosp.bufr.tables.BufrTables"); // only
                                                                                                              // load if
                                                                                                              // bufr.jar
                                                                                                              // is
                                                                                                              // present
            Class[] params = new Class[1];
            params[0] = String.class;
            Method method = bufrTablesClass.getMethod("addLookupFile", params);
            Object[] args = new Object[1];
            args[0] = filename;
            method.invoke(null, args); // static method has null for object

          } catch (Throwable e) {
            if (e instanceof FileNotFoundException) {
              errlog.append("bufrtable read failed on  " + filename + " = " + e.getMessage() + "\n");
            } else {
              errlog.append("bufr.jar is not on classpath\n");
            }
          }

          break;
        }
        case "Netcdf4Clibrary":
          // cdm does not have a dependency on netcdf4 (and we don't want to introduce one),
          // so we cannot refer to the Nc4Iosp.class and NetcdfClibrary.class object.
          String nc4IospClassName = "ucar.nc2.jni.netcdf.Nc4Iosp";
          // The setLibraryAndPath method from Nc4Iosp has been deprecated
          // and split into separated class: NetcdfClibrary
          String netcdfClibraryClassName = "ucar.nc2.ffi.netcdf.NetcdfClibrary";
          /*
           * <Netcdf4Clibrary>
           * <libraryPath>/usr/local/lib</libraryPath>
           * <libraryName>netcdf</libraryName>
           * <useForReading>false</useForReading>
           * </Netcdf4Clibrary>
           */
          String path = elem.getChildText("libraryPath");
          String name = elem.getChildText("libraryName");
          errlog.append(
              String.format("Netcdf4Clibrary from NJ22CONFIG: libraryPath = '%s', libraryName = '%s' \n", path, name));

          Element useForReadingElm = elem.getChild("useForReading");
          boolean useForReading = Boolean.parseBoolean(useForReadingElm.getText());
          errlog.append(String.format("    useForReading = '%s' \n", useForReading));

          boolean strict = Boolean.parseBoolean(useForReadingElm.getAttributeValue("strict"));
          errlog.append(String.format("    strictReader = '%s' \n", strict));

          if (path != null && name != null) {
            // reflection is used to decouple optional jars
            try {
              Class<?> netcdfClibraryClass =
                  RuntimeConfigParser.class.getClassLoader().loadClass(netcdfClibraryClassName);
              Method method =
                  netcdfClibraryClass.getMethod("setLibraryNameAndPath", String.class, String.class, boolean.class);
              method.invoke(null, path, name, strict); // static method has null for object
            } catch (Throwable e) {
              errlog.append(netcdfClibraryClassName + " is not on classpath\n");
            }
          }

          if (useForReading) {
            try {
              // Registers Nc4Iosp in front of all the other IOSPs already registered in NetcdfFile.<clinit>().
              // Crucially, this means that we'll try to open a file with Nc4Iosp before we try it with H5iosp.
              NetcdfFile.registerIOProvider(nc4IospClassName);
              NetcdfFiles.registerIOProvider(nc4IospClassName);
            } catch (IllegalAccessException | InstantiationException | ClassNotFoundException e) {
              errlog.append(String.format("Could not register IOSP '%s': %s%n", nc4IospClassName, e.getMessage()));
            }
          }
          break;
      }
    }
  }
}

