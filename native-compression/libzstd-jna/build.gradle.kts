/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

plugins { id("ncj-java-library-conventions") }

description = "Java bindings for decoding zstd compression using JNA."

extra["project.title"] = "zstd compression decoder using JNA"

dependencies {
  implementation(platform(project(":netcdf-java-platform")))

  api(ncjLibs.jna)

  implementation(project(":cdm-core"))

  implementation(ncjLibs.slf4j.api)

  testImplementation(platform(project(":netcdf-java-testing-platform")))

  testImplementation(project(":cdm-test-utils"))

  testImplementation(ncjLibs.google.truth)

  testImplementation(ncjLibs.junit5.jupiterApi)

  testRuntimeOnly(project(":libzstd-native"))

  testRuntimeOnly(ncjLibs.junit5.platformLauncher)
  testRuntimeOnly(ncjLibs.junit5.jupiterEngine)
  testRuntimeOnly(ncjLibs.logback.classic)
}
