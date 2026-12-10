---
title: Upgrading to netCDF-Java version 5.x
last_updated: 2026-12-10
sidebar: netcdfJavaTutorial_sidebar
toc: false
permalink: upgrade.html
---

## Requirements

* Java {{ site.java_version_runtime }} or later is required to use the library.
* Java {{ site.java_version_build }} is required to build the library.

## Quick Navigation
* [Summary of changes for v5.12.x](#netcdf-java-changes-512x)
* [Summary of changes for v5.11.x](#netcdf-java-changes-511x)
* [Summary of changes for v5.10.x](#netcdf-java-changes-510x)
* [Summary of changes for v5.9.x](#netcdf-java-api-changes-59x)
* [Summary of changes for v5.8.x](#netcdf-java-api-changes-58x)
* [Summary of changes for v5.7.x](#netcdf-java-api-changes-57x)
* [Summary of changes for v5.6.x](#netcdf-java-api-changes-56x)
* [Summary of changes for v5.5.x](#netcdf-java-api-changes-55x)
* [Summary of changes for v5.4.x](#netcdf-java-api-changes-54x)
* [Summary of changes for v5.3.x](#netcdf-java-api-changes-53x)
* [Summary of changes for v5.2.x](#netcdf-java-api-changes-52x)
* [Summary of changes for v5.1.x](#netcdf-java-api-changes-51x)
* [Summary of changes for v5.0.x](#netcdf-java-api-changes-50x)

## netCDF-Java Changes (5.12.x)

Point release notes:
* [5.12.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.12.0){:target="_blank"} (_yyyy-mm-dd, unreleased_)

### NEXRAD Level II decoding performance

Reading compressed NEXRAD Level II (AR2V) files is more efficient in 5.12.0.
These files are made of many bzip2-compressed blocks, and the blocks are now decompressed in parallel on a thread pool.
**Server environments:** If you run netCDF-Java inside a web application or another container that can stop or reload your code while the JVM keeps running, call `ucar.nc2.iosp.nexrad2.Nexrad2IOServiceProvider.shutdownDecodePool()` when your application shuts down (for example, in a `ServletContextListener.contextDestroyed()` method).
If you do not, the pool's threads can keep running after your application stops and stop its classloader from being garbage collected.
Applications that end by exiting the JVM do not need to call it.

## netCDF-Java Changes (5.11.x)

Point release notes:
* [5.11.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.11.0){:target="_blank"} (_2026-09-30_)
* [5.11.1](https://github.com/Unidata/netcdf-java/releases/tag/v5.11.1){:target="_blank"} (_2026-12-07_)

This release expands data capabilities by adding GRIB2 template 3.33 and RRFS aerosol product support, upgrading NCEP GRIB2 tables to v37.0.0, and improving xpublish DAP2 compatibility.
It also optimizes GRIB decoding performance and memory efficiency through lazy coordinate generation, array reuse, and consolidated scaled value decoding, alongside Gradle and dependency updates.
Key bug fixes resolve issues in projections and coordinate variable calculations, as well as NcML aggregation errors with pre-enhanced datasets.
Additionally, the update addresses data parsing bugs involving unpacked min/max values and unsigned variables, as well as fixing the toolsUI Coverage selector.

### security release (5.11.1)

netCDF-java 5.11.1 addresses a security vulnerability related to XML processing (THREDDS client catalogs, NcML documents).
Maliciously crafted XML documents (THREDDS Client Catalogs, NcML documents, etc.) can lead to local file disclosure and, in server environments, Server-Side Request Forgery (SSRF).
All users are strongly encouraged to upgrade to this version as soon as possible, as there are no in-place mitigations for this vulnerability.
Users should continue to remain vigilant and exercise extreme caution when interacting with untrusted data sources and files.

## netCDF-Java Changes (5.10.x)

Point release notes:
* [5.10.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.10.0){:target="_blank"} (_2026-06-24_)

Starting with 5.10.0, the netCDF-Java library requires Java 17 to build (although the build will produce Java 8 bytecode, so the minimum supported version is still Java 8).

The 5.10.0 release adds support for reading blosc compressed data using the C-Blosc2 native library.
The new artifact for JNA support is `edu.ucar.unidata:libblosc2-jna`.
The jar containing native libraries for C-Blosc2 is `edu.ucar.unidata:libblosc2-native:2.23.1.0` (v2.23.1 of C-Blosc2).
Additionally, version 1.1.7.0 of the `libaec-native` artifact is available (v1.1.7 of libaec).
More information regarding the use of the native jars can be found in the [using netCDF-java artifacts documentation](using_netcdf_java_artifacts.html#native-compression-code).

The 5.10.x release extends support for GRIB1 and GRIB2 feature collections against by object storage.
Much of the infrastructure backing other types of feature collections has also been extended to work against object storage.
If GRIB index files exist in the object store, they will be used.
If they do not exist, they will be created in the local cdm cache (default location is `~/.unidata/cache/`).

For users of our uber jars (i.e. `netcdfAll`, `ncIdv`, `toolsUI`), we now produce Software Bill of Materials (SBOMs) following the CycloneDX standard (driven by the OWASP Foundation).
These SBOMs detail all the dependencies included in the uber jars, including the transitive dependencies.
The SBOMs are available on the [Unidata downloads site](https://downloads.unidata.ucar.edu/netcdf-java/){target="_blank"} as well as the [GitHub release page](https://github.com/Unidata/netcdf-java/releases){target="_blank"}.

Full release notes, including a list of bug fixes and updated 3rd party dependencies, can be found on the [GitHub release page](https://github.com/Unidata/netcdf-java/releases){target="_blank"}.

### Native jar group name changes

Going forward, all native jars will be published under the `edu.ucar.unidata` group.
Their version will match the version of the native library that they contain, plus a build number.
This is to help make clear which version of the native library is being used by the jar.
Starting with this release, `libaec-native` will be published under the `edu.ucar.unidata` group as well.
Consider using the netcdf-java-bom artifact to manage your netCDF-Java dependencies, as it will always contain the latest versions of the native jars.
The new `edu.ucar.unidata:libaec-native:1.1.3.0` is equivalent to the previous `edu.ucar:libaec-native:5.9.1`.
Please use the new group name for any `*-native` artifacts going forward.

## netCDF-Java API Changes (5.9.x)

Point release notes:
* [5.9.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.9.0){:target="_blank"} (_2025-08-08_)
* [5.9.1](https://github.com/Unidata/netcdf-java/releases/tag/v5.9.1){:target="_blank"} (_2025-09-09_)

The 5.9.x release includes bug fixes around zarr support, scaling of projection parameters, and setting of the library path for the netCDF-C library.
Additionally, udunits grammar code is now generated at build time, HTTP errors when disambiguating http/https locations has been improved, and scanning for filter providers is done once during initialization.
EnhancementProviders are now loaded upon VariableDS instantiation, fixing a critical multithreaded environment related bug.
Several ToolsUI improvements have been made as well.
Finally, several third party libraries have been upgraded.
Please see the release notes on GitHub for more details on additions, enhancements, and bug fixes.

Note: we are looking to update the minimum version of the JVM we support for the project (currently Java 8).
Please consider taking a moment to participate in the [poll on GitHub](https://github.com/Unidata/netcdf-java/discussions/1468){:target="_blank"}.

## netCDF-Java API Changes (5.8.x)

Point release notes:
* [5.8.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.8.0){:target="_blank"} (_2025-05-08_)

The 5.8.x release adds basic support for decoding using libaec via native libraries in support of GRIB2 DRS 42, which uses CCSDS compression.
The release also adds limited support for the General Unstructured Grid (template 101).
Additionally, various GRIB and BUFR tables have been updated.
Time coordinates on scan aggregations can now be configured to produce uduints based coordinates values.
Improvements were also made to Zarr support, including the addition of scalar array support.
Please see the release notes on GitHub for more details on additions, enhancements, and bug fixes.

## netCDF-Java API Changes (5.7.x)

Point release notes:
* [5.7.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.7.0){:target="_blank"} (_2025-01-06_)

5.7.x adds support for a service provider interface for applying enhancements by NSF Unidata summer intern Leo Matak (see https://www.unidata.ucar.edu/blogs/developer/entry/extensible-ncml-for-ai-ml for more information!).
BUFR support has been enhanced to include multi-category messages thanks to an external contribution from github user @Yaqiang!
Please see the release notes on GitHub for more details on additions, enhancements, and bug fixes.

## netCDF-Java API Changes (5.6.x)

Point release notes:
* [5.6.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.6.0){:target="_blank"} (_2024-07-16_)

5.6.x contains significant improvements to DAP4, Zarr, and Sigmet IOSP support.
Zarr support includes a new API for the Filters package.
Two new pre-processing modules are now available as NcML enhancements: Standardize and Normalize.

## netCDF-Java API Changes (5.5.x)

Point release notes:
* [5.5.2](https://github.com/Unidata/netcdf-java/releases/tag/v5.5.2){:target="_blank"} (_2022-1-05_)
* [5.5.1](https://github.com/Unidata/netcdf-java/releases/tag/v5.5.1){:target="_blank"} (_2021-12-20_)
* `5.5.0` was released but not announced.
  It should not be used.
  
5.5.x is the first release that includes read support for [Zarr](https://zarr.readthedocs.io/en/stable/index.html){:target="_blank"}. 
There is also a new package for filters, `ucar.ma2.filters`, which allows user-provided compressors and filters to be supplied through a [Service Provider Interface](https://www.baeldung.com/java-spi){:target="_blank"}.
Read about Zarr support and the `filter` package [here](reading_zarr.html)

## netCDF-Java API Changes (5.4.x)

Point release notes:
* [5.4.2](https://github.com/Unidata/netcdf-java/releases/tag/v5.4.2){:target="_blank"} (_2021-08-26_)
* [5.4.1](https://github.com/Unidata/netcdf-java/releases/tag/v5.4.1){:target="_blank"} (_2020-12-17_)
* `5.4.0` was released but not announced.
  It should not be used.

Much of the work in 5.4.x is focused on establishing a public API.
We now publish two sets of javadocs - [with](../javadoc-with-deprecations/){:target="_blank"} and [without deprecations](../javadoc/){:target="_blank"}.
For more information about these efforts and why this work is being done, please visit ([link](https://www.unidata.ucar.edu/blogs/developer/entry/netcdf-java-looking-ahead){:target="_blank"}).
Only those classes and methods outlined in the javadocs [without deprecations](../javadoc/) will exist in the next major release of netCDF-Java (`v6.0`).

For more information about the changes in this release, please visit the [netCDF-Java github wiki](https://github.com/Unidata/netcdf-java/wiki#public-api-details){:target="_blank"}.

## netCDF-Java API Changes (5.3.x)

Point release notes:
* [5.3.3](https://github.com/Unidata/netcdf-java/releases/tag/v5.3.3){:target="_blank"} (_2020-06-18_)
* [5.3.2](https://github.com/Unidata/netcdf-java/releases/tag/v5.3.2){:target="_blank"} (_2020-04-29_)
* `5.3.0` and `5.3.1` were released but not announced due to various issues with the release process.
  These should not be used.

### Opening remote files on Object Stores that support the AWS S3 API

Object Store support has been extended to interface with any AWS S3 API compatible system, and has been tested against Google Cloud Storage, Azure Blob Storage, ActiveScale Object Store, and Ceph.
Note: AWS specific S3 support was added in `5.3`.
Objects were identified using a specific URI of the form `s3://bucket-name/key`.
Usage of that URI has been deprecated in favor of the more flexible `cdms3 ":" [ // [ userinfo "@" ] host [ ":" port ] / ]  [path] "/" bucket_name ? key`.
For more information, see the [DatasetUrl](dataset_urls.html#object-stores) documentation.

## netCDF-Java API Changes (5.2.x)

Point release notes:
* [5.2.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.2.0){:target="_blank"} (_2019-10-23_)

### netcdf-java artifact changes

The following artifacts have changed:
* The `cdm` artifact has been split into:
    * `cdm-core`
    * `cdm-radial`
    * `cdm-misc`
* The `visadCdm` artifact has been split into:
* `cdm-mcidas`
* `cdm-vis5d`
* The `clcommon` artifact has been renamed to `cdm-image`

None of these moves resulted in an API break.
This move is a stepping stone towards supporting the Java Platform Module System in future releases of netCDF-Java.
At this very least, this change will require updating your build scripts to use `cdm-core` over `cdm`.
For information on what is included in the new modules, please visit the [Using netCDF-Java Maven Artifacts](using_netcdf_java_artifacts.html) documentation.

### Allow HTTPRandomAccessFile maximum buffer size to be set by System Property

When reading a remote file over http using byte-range requests, the default buffer size [can result in the need for a large heap](https://www.unidata.ucar.edu/mailing_lists/archives/netcdf-java/2019/msg00016.html){:target="_blank"}.
Starting with v5.2.0, users can set the maximum buffer size in bytes using the Java System Property `ucar.unidata.io.http.maxHTTPBufferSize` (default is 10 MB).

## netCDF-Java API Changes (5.1.x)

Point release notes:
* [5.1.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.1.0){:target="_blank"} (_2019-09-18_)

### Many checked exceptions removed

Many unneeded checked Exceptions were removed in 5.1.
In some cases, you may need to change your code to remove Exception handling.
For example, the `buildFrom*` methods from `thredds.client.catalog.builder.CatalogBuilder` no longer throw `IOException`s.

### CFGridCoverageWriter2

* The `writeOrTestSize` method of `CFGridCoverageWriter2` has been refactored into two new methods:
    * Check size of file before writing:
      ~~~java
      ucar.nc2.util.Optional<Long> getSizeOfOutput(CoverageCollection gdsOrg, List<String> gridNames,
                                                   SubsetParams subset, boolean tryToAddLatLon2D)
      ~~~
    * Write file and return size:
      ~~~java
      ucar.nc2.util.Optional<Long> write(CoverageCollection gdsOrg, List<String> gridNames,
                                         SubsetParams subset, boolean tryToAddLatLon2D,
                                         NetcdfFileWriter writer)
      ~~~

### ucar.nc2.constants.CDM.utf8Charset Removed

`ucar.nc2.constants.CDM.utf8Charset` has been removed in favor of `java.nio.charset.StandardCharsets.UTF_8`

### Limit use of org.joda.time

Remove usages of `org.joda.time` outside of `ucar.nc2.time`.

## netCDF-Java API Changes (5.0.x)

### Overview

A number of API enhancements have been made to take advantage of evolution in the Java language, for example _try-with-resource_ and _foreach_ constructs.
The use of these make code simpler and more reliable.

Deprecated classes and methods have been removed, and the module structure and third-party jar use has been improved.

Java WebStart has been deprecated as of [Java 9](https://www.oracle.com/technetwork/java/javase/9-deprecated-features-3745636.html#JDK-8184998){:target="_blank"}.
As such, we no longer utilize WebStart.

Point release notes:
* [5.0.0](https://github.com/Unidata/netcdf-java/releases/tag/v5.0.0){:target="_blank"} (_2019-07-29_)

### Unsigned Types

* `DataType` now has unsigned types: `UBYTE`, `USHORT`, `UINT`, `ULONG`
* `Array`, `ArrayScalar`, `ArrayByte`, `ArrayInt`, `ArrayShort`, `ArrayLong` factory and constructor methods now require `isUnsigned` parameter.
* `Array.factory(class, shape)` &rarr; `Array.factory(DataType, shape)` or `Array.factory(dataType, class, shape)`
* `Array.get1DJavaArray(Class)` &rarr; `Array.get1DJavaArray(DataType)` or `Array.get1DJavaArray(Class, isUnsigned)`
* Remove `Array.setUnsigned()`, `Variable.setUnsigned()`
* `Variable.getUnsigned()` &rarr; `Variable.getDataType().getUnsigned()`
* `new Attribute(String name, List values)` &rarr; `new Attribute(String name, List values, boolean isUnsigned)`
* `StructureDataScalar.addMember(String name, String desc, String units, DataType dtype, boolean isUnsigned, Number val)` &rarr; `StructureDataScalar.addMember(String name, String desc, String units, DataType dtype, Number val)`

### Variable Length (vlen) Dimensions and Variables

* The CDM data model is clarified to allow _vlen_ dimensions only in the outermost (fastest changing) Dimension.
* Reading a Variable with only a single _vlen_ Dimension will result in a regular Array.
* Reading a Variable with a nested _vlen_ Dimension will result in an ArrayObject containing regular Arrays of independent lengths.
* In both cases the returned array's `DataType` will be the primitive type.
* Previously the exact Array class and DataType returned from a read on a vlen was not well-defined.
* Use `Array.isVlen()` to discover if an Array represents vlen data.
* `ArrayObject.factory(Class classType, Index index)` is now `ArrayObject.factory(DataType dtype, Class classType, boolean isVlen, Index index)`
* Use `Array.makeVlenArray(int[] shape, Array[] data)` to construct _vlen_ data.

### AutoCloseable

_AutoCloseable_ was introduced in Java 7, along with the _try-with-resources_ language feature.
Use of this feature makes code more readable and more reliable in ensuring that resources (like file handles) are released when done.
We strongly recommend that you modify your code to take advantage of it wherever possible.
For example:

~~~java
 try (NetcdfFile ncfile = NetcdfFile.open(location)) {
    ...
 } catch (IOException ioe) {
   // handle ioe here, or propagate by not using catch clause
 }
~~~

* The following now implement _AutoCloseable_, so can be the target of _try-with-resource_:
* `NetcdfFile`, `NetcdfFileWriter`
* `HTTPMethod`, `HTTPSession`
* `FeatureDataset`, `CoverageDataset`, `CoverageDatasetCollection`
* `CFPointWriter`, `Grib2NetcdfFile`
* ArrayStructure (deprecate _finish()_)
* `PointFeatureCollectionIterator` (`finish()` method now deprecated)
* `StructureDataIterator`, `PointFeatureIterator`, `PointFeatureCollectionIterator`, `NestedPointFeatureCollectionIterator`
* `thredds.client.catalog.tools.DataFactory.Result`

### Iterable

_Iterable_ was introduced in Java 7, along with the _foreach_ language feature, and makes code more readable with less boilerplate.
For example:

~~~java
for (StructureData sdata : myArrayStructure) {
    // ...
}
~~~

* The following now implement `Iterable<>`, and so can be the target of _foreach_:
* `Range` implements `Iterable<Integer>` (replace `first()`, `last()`, `stride()` methods)
* `ArrayStructure` implements `Iterable<StructureData>` (replace `getStructureDataIterator()` method)
* `PointFeatureIterator` extends `Iterator<PointFeature>`  (`finish()` method deprecated)
* In order for `PointFeatureIterator` to implement `Iterator<PointFeature>`, the `hasNext()` and `next()` methods cannot throw `IOException`.
  The interface is changed to remove `throws IOException`, which will now be wrapped in `RuntimeException`.
* `PointFeatureCollection` implements `Iterable<PointFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `StationTimeSeriesFeatureCollection` implements `Iterable<StationTimeSeriesFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `ProfileFeatureCollection` implements `Iterable<ProfileFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `TrajectoryFeatureCollection` implements `Iterable<TrajectoryFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `StationProfileFeature` implements `Iterable<ProfileFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `StationProfileFeatureCollection` implements `Iterable<StationProfileFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `SectionFeature` implements `Iterable<ProfileFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)
* `SectionFeatureCollection` implements `Iterable<SectionFeature>` (replace `hasNext()`, `next()`, `finish()`, `resetIteration()` methods)

### ucar.nc2.util.DiskCache2

* All instances of `DiskCache2` now have one cleanup thread
* The `DiskCache2.exit()` method is now static and need only be called once when the application is exiting.
* `DiskCache2.setLogger()` is removed.
* `DiskCache2.cleanCache(File dir, StringBuffer sbuff, boolean isRoot)` is now `DiskCache2.cleanCache(File dir, Formatter sbuff, boolean isRoot)`
* deprecated methods are removed: `setCachePathPolicy(int cachePathPolicy, String cachePathPolicyParam)`, `setPolicy(int cachePathPolicy)`
* logging of routine cache cleanup is now at `DEBUG` level

### ucar.ma2.Range

* `Range.copy(String name)` replaced by `Range.setName(String name)`
* `Range.getIterator()` deprecated, use `Range.iterator()`

Currently a `Range` is specified by _start:end:stride_
In the future, may be extended with subclasses `RangeScatter` and `RangeComposite`
You should use the iterator now to ensure correct functionality.
To iterate over the values of the `Range`:

~~~java
for (int i=range.first(); i<=range.last(); i+= range.stride()) {    // REPLACE THIS
 // ...
}

for (int i : range) {  // USE THIS
 // ...
}
~~~

### ucar.nc2.util.cache

* `FileCache` and `FileFactory` take a `DatasetUrl` instead of a String `location`

### ucar.nc2.dataset

In order to disambiguate remote protocols, all using _http:_, the utility method `DatasetUrl.findDatasetUrl(location)` is used to determine the protocol and capture the result in a `DatasetUrl` object.
Because this can be expensive, the `DatasetUrl` should be calculated once and kept for the duration of the dataset access.
When the protocol is already known, the `DatasetUrl(ServiceType protocol, String location)` constructor may be used.
The API is changed to allow/require the application to compute these `DatasetUrls`.

* `NetcdfDataset.acquireDataset()` takes a `DatasetUrl` instead of a String location.
* the general method of `NetcdfDataset.openDataset()` takes a DatasetUrl instead of a String location.
  Variants use a String location, and call `DatasetUrl.findDatasetUrl(location)`.

* `CoordinateAxis2D.getMidpoints()` was deprecated and now removed, use `getCoordValuesArray()`

### ucar.nc2.ft.PointFeature

* Added method `getTimeUnit()`. An implementation exists in `ucar.nc2.ft.point.PointFeatureImpl`, so if your
  `PointFeature` extends it, you shouldn't need to do any work.
* Removed method `getObservationTimeAsDate()`. Instead, use `getObservationTimeAsCalendarDate().toDate()`.
* Removed method `getNominalTimeAsDate()`. Instead, use `getNominalTimeAsCalendarDate().toDate()`.
* Removed method `getData()`. Instead, use `getDataAll()`.

### ucar.ma2.MAMath

* Added method `equals(Array, Array)`. It is intended for use in `Object.equals()` implementations.
  This means, among other things, that corresponding floating-point elements must be exactly equal, not merely within
  some epsilon of each other.
* Added method `hashCode(Array array)`. It is intended for use in `Object.hashCode()` implementations and is
  compatible with `equals(Array, Array)`.
* Renamed `isEqual(Array, Array)` to `nearlyEquals(Array, Array)`. This was done to avoid (some) confusion with the new
  `equals(Array, Array)`, and to highlight that this method performs _approximate_ comparison of floating-point numbers,
  instead of the exact comparison done by `equals(Array, Array)`.

### Coordinate Systems

* `ucar.nc2.dataset.CoordTransBuilderIF` is split into `ucar.nc2.dataset.builder.HorizTransformBuilderIF` and `ucar.nc2.dataset.builder.VertTransformBuilderIF`
* `HorizTransformBuilderIF` now uses `AttributeContainer` instead of `NetcdfDataset`, `Variable`
* `CoordinateTransform.makeCoordinateTransform(NetcdfDataset ds, Variable ctv)` is now `ProjectionCT makeCoordinateTransform(AttributeContainer ctv)`
* Previously, the optional _false_easting_ and _false_northing_ should match the units of the _x_ and _y_ projection coordinates in `ucar.nc2.dataset.CoordinateSystem`
* `List<Dimension> getDomain()` &rarr; `Collection<Dimension> getDomain()`
* boolean `isSubset(List<Dimension> subset, List<Dimension> set)` &rarr; `isSubset(Collection<Dimension> subset, Collection<Dimension> set)`

### Feature Datasets

* `ucar.nc2.dt.TypedDatasetFactory` has been removed. Use `ucar.nc2.ft.FeatureDatasetFactoryManager`
* `ucar.nc2.dt.grid` is deprecated (but not removed) and is replaced by `ucar.nc2.ft2.coverage`
* `ucar.nc2.dt.point` and `ucar.nc2.dt.trajectory` have been removed, replaced by `ucar.nc2.ft.\*`
* In `FeatureDataset`, deprecated methods `getDateRange()`, `getStartDate()`, `getStartDate()` have been removed
* In `FeatureDataset`, mutating method removed: `calcBounds()`

### Point Feature Datasets (`ucar.nc2.ft` and `ucar.nc2.ft.point`)

* `FeatureCollection` has been renamed to `ucar.nc2.ft.DsgFeatureCollection` for clarity.
* `SectionFeature` and `SectionFeatureCollection` have been renamed to `TrajectoryProfileFeature`, `TrajectoryProfileFeatureCollection` for clarity.
* `FeatureType.SECTION` renamed to `FeatureType.TRAJECTORY_PROFILE` for clarity.
* `NestedPointFeatureCollection` has been removed, use `PointFeatureCC` and `PointFeatureCCC` instead when working with `DsgFeatureCollection` in a general way.
* In all the Point Feature classes, `DateUnit`, `Date`, and `DateRange` have been replaced by `CalendarDateUnit`, `CalendarDate`, and `CalendarDateRange`:
* In `PointFeature` and subclasses, deprecated methods `getObservationTimeAsDate()`, `getNominalTimeAsDate()` have been removed
* In `ProfileFeature`, `getTime()` returns `CalendarDate` instead of `Date`
* In `PointFeature` implementations and subclasses, all constructors use `CalendarDateUnit` instead of `DateUnit`, and all `subset()` and `flatten()` methods use `CalendarDateRange`, not `DateRange`
* In `CFPointWriter` subclasses, all constructors use `CalendarDateUnit` instead of `DateUnit`
* In `PointFeature`, deprecated method `getData()` is removed; usually replace it with `getDataAll()`
* In `PointFeatureCollection`, mutating methods are removed: `setCalendarDateRange()`, `setBoundingBox()`, `setSize()`, `calcBounds()`
* The time and altitude units for the collection can be found in the `DsgFeatureCollection`, and you can get the collection object from `PointFeature.getFeatureCollection()`
* In `PointFeatureIterator` and subclasses, methods `setCalculateBounds()`, `getDateRange()`, `getCalendarDateRange()`, `getBoundingBox()`, `getSize()` have been removed. That information is obtained from the `DsgFeatureCollection`.
* In `PointFeatureIterator` and subclasses, `setBufferSize()` bas been removed.
* In `PointFeatureCollection` and subclasses, `getPointFeatureIterator()` no longer accepts a `bufferSize` argument.

### Coverage Feature Datasets (`ucar.nc2.ft2.coverage`)

* Completely new package `ucar.nc2.ft2.coverage` that replaces `ucar.nc2.dt.grid`
  The class `FeatureDatasetCoverage` replaces `GridDataset`.
* Uses of classes in `car.nc2.dt.grid` are deprecated, though the code is still in the core jar file for now.
* For new API see [Coverage Datasets](coverage_feature.html)
* `FeatureType.COVERAGE` is the general term for `GRID`, `FMRC`, `SWATH`, `CURVILINEAR` types.
  Previously, `GRID` was used as the general type, now it refers to a specific type of Coverage.
  Affects `FeatureDatasetFactoryManager.open(FeatureType wantFeatureType, ...)`

### Shared Dimensions

* `Group.addDimension` and `Group.addDimensionIfNotExists` methods now throw an `IllegalArgumentException` if the
  dimension isn't shared.
* `NetcdfFileWriter.addDimension` methods no longer have an `isShared` parameter. Such dimensions should always be
  shared and allowing them to be private is confusing and error-prone.

### Catalog API

* All uses of classes in `thredds.catalog` are deprecated. If you still need these, you must add `legacy.jar` to your path.
* TDS and CDM now use `thredds.server.catalog` and `thredds.client.catalog`. The APIs are different, but with equivalent functionality to thredds.catalog.
* `thredds.client.DatasetNode` now has `getDatasetsLogical()` and `getDatasetsLocal()` that does or does not dereference a `CatalogRef`, respectively.
  You can also use `getDatasets()` which includes a dereferenced catalog if it has already been read.
