---
title: CDM File Types
last_updated: 2026-12-05
sidebar: netcdfJavaTutorial_sidebar
toc: false
permalink: file_types.html
---

The NetCDF-Java/CDM library provides a uniform API to many different scientific file formats and remote access protocols.
Generally, application programmers should respect the encapsulation of these formats.
When information is needed about the underlying file type, `NetcdfFile.getFileTypeId()`, `NetcdfFile.getFileTypeVersion()`, and `NetcdfFile.getFileTypeDescription()` methods can be called.

The **ID** identifies the file format and can be used in application code.
**Version** information should have a standard form for each file type, but the form may differ between file types.
The **Description** is human-readable and may present variations when appropriate, such as adding processing history, etc.
The **Reference URL**(s) in this table are informational, and may change as needed.

Implementations of `IOServiceProvider` provide these methods. To use an IOSP, include its module in your NetCDF-Java build.
For more information on including modules in your build, see [here](using_netcdf_java_artifacts.html).

To register your format/IOServiceProvider, or to send corrections and additions to this table, please open a [GitHub issue](https://github.com/Unidata/netcdf-java/issues/new?title=Documentation%20feedback).

| ID | Description | Module | Reference URL |
| --- | --- | --- | --- |
| BUFR | WMO Binary Universal Form | `bufr` | <http://www.wmo.int/pages/prog/www/WMOCodes/OperationalCodes.html/> |
| CINRAD | Chinese Level-II Base Data | `cdm-radial` | <http://www.cinrad.com/> |
| DMSP | Defense Meteorological Satellite Program | `cdm-misc` | <http://dmsp.ngdc.noaa.gov/> |
| DORADE | DOppler RAdar Data Exchange Format | `cdm-radial` | <http://www.eol.ucar.edu/rsf/UserGuides/SABL/DoradeFormat/DoradeFormat.html> <http://www.eol.ucar.edu/instrumentation/airborne-instruments/eldora/> |
| FYSAT | Chinese FY-2 satellite image data in AWX format | `cdm-image` | <http://satellite.cma.gov.cn/> |
| GempakGrid | GEMPAK Gridded Data | `cdm-mcidas` | <https://www.unidata.ucar.edu/software/gempak/> |
| GempakSounding | GEMPAK Sounding Data | `cdm-mcidas` | <https://www.unidata.ucar.edu/software/gempak/> |
| GempakSurface | GEMPAK Surface Observation Data | `cdm-mcidas` | <https://www.unidata.ucar.edu/software/gempak/> |
| GHCNM | Global Historical Climatology Network monthly data | `cdm-misc` | <https://www.ncei.noaa.gov/products/land-based-station/global-historical-climatology-network-monthly> |
| GINI | GOES Ingest and NOAAPORT Interface | `cdm-image` | <http://weather.unisys.com/wxp/Appendices/Formats/GINI.html> |
| GRIB-1 | WMO GRIB Edition 1 | `grib` | <http://www.wmo.ch/pages/prog/www/WMOCodes/Guides/GRIB/GRIB1-Contents.html> |
| GRIB-2 | WMO GRIB Edition 2 | `grib` | <http://www.wmo.ch/pages/prog/www/WMOCodes/Guides/GRIB/GRIB2_062006.pdf> |
| GradsBinaryGrid | GrADS binary gridded data | `cdm-misc` | |
| GTOPO | USGS GTOPO digital elevation model | `cdm-misc` | <http://edc.usgs.gov/products/elevation/gtopo30/gtopo30.html> |
| HDF4 | Hierarchical Data Format, version 4 | `cdm-core` | <http://www.hdfgroup.org/products/hdf4/> |
| HDF4-EOS | HDF-EOS data using HDF4 | `cdm-core` | |
| HDF5 | Hierarchical Data Format, version 5 | `cdm-core` | <http://www.hdfgroup.org/HDF5/> |
| HDF5-EOS | HDF-EOS data using HDF5 | `cdm-core` | |
| IGRA-POR | Integrated Global Radiosonde Archive period-of-record data | `cdm-misc` | <https://www.ncei.noaa.gov/products/weather-balloon/integrated-global-radiosonde-archive> |
| McIDASArea | McIDAS area file | `cdm-mcidas` | <http://www.ssec.wisc.edu/mcidas/doc/misc_doc/area2.html> |
| McIDASGrid | McIDAS grid file | `cdm-mcidas` | <http://www.ssec.wisc.edu/mcidas/doc/prog_man/2006>  <http://www.ssec.wisc.edu/mcidas/doc/prog_man/2006/formats-20.html#22077> |
| ncstream | NetCDF streaming protocol | `cdm-core` | |
| ncstreamRemote | Remote NetCDF streaming protocol | `cdm-core` | [CdmRemote datasets](dataset_urls.html#cdmremote-datasets) |
| NetCDF | NetCDF classic format | `cdm-core` | <https://www.unidata.ucar.edu/software/netcdf/index.html> |
| NetCDF-4 | NetCDF-4 format on HDF5 | `cdm-core` | <https://www.unidata.ucar.edu/software/netcdf/index.html> |
| NEXRAD2 | NEXRAD Level-II Base Data | `cdm-radial` | <http://www.ncdc.noaa.gov/oa/radar/radarresources.html> <http://www.tsc.com/SETS/_3TDWR.htm> |
| NIDS | NEXRAD Level-III (NIDS) Products | `cdm-radial` | <http://www.ncdc.noaa.gov/oa/radar/radarresources.html> |
| NLDN | National Lightning Detection Network | `cdm-misc` | <http://www.vaisala.com/weather/products/aboutnldn.html> |
| NMCon29 | NMC Office Note 29 | `cdm-misc` | <http://www.emc.ncep.noaa.gov/mmb/data_processing/on29.htm/> |
| NOWRAD | NOWRAD Products | `cdm-radial` | |
| OPeNDAP | Open-source Project for a Network Data Access Protocol | `opendap` | <http://opendap.org/> |
| Shapefile | ESRI shapefile | `cdm-misc` | |
| SIGMET | SIGMET-IRIS weather radar | `cdm-radial` | <http://www.vaisala.com/en/defense/products/weatherradar/Pages/IRIS.aspx> |
| UAMIV | CAMx UAM-IV formatted files | `cdm-radial` | <http://www.camx.com/> |
| UniversalRadarFormat | Universal Radar Format | `cdm-radial` | <ftp://ftp.sigmet.com/outgoing/manuals/program/cuf.pdf> |
| USPLN | US Precision Lightning Network | `cdm-misc` | <http://www.uspln.com/> |
| Vis5D | Vis5D grid file | `cdm-vis5d` | <http://www.ssec.wisc.edu/~billh/vis5d.html> |
| Zarr | Zarr v2 dataset | `cdm-zarr` | [Reading Zarr](reading_zarr.html) |

The `cdm-s3` module provides [access to datasets on object stores](dataset_urls.html#object-stores). The underlying format determines the file type ID.
