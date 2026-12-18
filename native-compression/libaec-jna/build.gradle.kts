/*
 * Copyright (c) 2025-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

plugins { id("ncj-java-library-conventions") }

description = "Java bindings for decoding libaec compression using JNA."

extra["project.title"] = "libaec compression decoder using JNA"

dependencies {
  implementation(platform(project(":netcdf-java-platform")))

  api(ncjLibs.jna)

  implementation(ncjLibs.slf4j.api)

  testImplementation(platform(project(":netcdf-java-testing-platform")))

  testImplementation(project(":cdm-test-utils"))

  testImplementation(ncjLibs.google.truth)

  testImplementation(ncjLibs.junit5.jupiterApi)

  testRuntimeOnly(project(":libaec-native"))

  testRuntimeOnly(ncjLibs.junit5.platformLauncher)
  testRuntimeOnly(ncjLibs.junit5.jupiterEngine)
  testRuntimeOnly(ncjLibs.logback.classic)
}
