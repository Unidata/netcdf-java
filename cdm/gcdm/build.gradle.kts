/*
 * Copyright (c) 2025-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

import com.github.psxpaul.task.JavaExecFork
import com.google.protobuf.gradle.id
import org.gradle.kotlin.dsl.get

plugins {
  id("ncj-java-library-conventions")
  application
  id("ncj-protobuf-conventions")
  alias(ncjLibs.plugins.execfork)
}

description = "gRPC client and server implementation of CDM Remote Procedure Calls (gCDM)."

project.extra["project.title"] = "CDM Remote Procedure Calls"

dependencies {
  implementation(platform(project(":netcdf-java-platform")))

  api(project(":cdm-core"))

  implementation(ncjLibs.grpc.protobuf)
  implementation(ncjLibs.grpc.stub)
  implementation(ncjLibs.slf4j.api)

  compileOnly(ncjLibs.tomcat.annotationsApi)

  runtimeOnly(project(":bufr"))
  runtimeOnly(project(":grib"))

  runtimeOnly(ncjLibs.grpc.nettyShaded)
  runtimeOnly(ncjLibs.logback.classic)

  testImplementation(platform(project(":netcdf-java-testing-platform")))

  testImplementation(project(":cdm-test-utils"))
  testImplementation(project(":netcdf4"))

  testImplementation(ncjLibs.commons.io)
  testImplementation(ncjLibs.google.truth)
  testImplementation(ncjLibs.grpc.testing)
  testImplementation(ncjLibs.mockito.core)

  testImplementation(ncjLibs.junit5.jupiterApi)
  testImplementation(ncjLibs.junit5.jupiterParams)

  testRuntimeOnly(ncjLibs.junit5.platformLauncher)
  testRuntimeOnly(ncjLibs.junit5.jupiterEngine)
}

val libCatalog = extensions.getByType(VersionCatalogsExtension::class.java).named("ncjLibs")

protobuf {
  protoc { artifact = libCatalog.findLibrary("protobuf-protoc").get().get().toString() }
  plugins {
    id("grpc") {
      artifact = libCatalog.findLibrary("grpc-protocGenGrpcJava").get().get().toString()
    }
  }
  generateProtoTasks {
    ofSourceSet("main").forEach {
      it.plugins {
        // Apply the "grpc" plugin whose spec is defined above, without options.
        id("grpc")
      }
    }
  }
}

application { mainClass = "ucar.gcdm.server.GcdmServer" }

val startDaemon =
  tasks.register<JavaExecFork>("startDaemon") {
    classpath = sourceSets.main.get().runtimeClasspath
    main = "ucar.gcdm.server.GcdmServer"
    // To attach the debugger to the gcdm server add to the jvmArgs
    // '-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005'
    jvmArgs = listOf("-Xmx512m", "-Djava.awt.headless=true")
    standardOutput = project.layout.buildDirectory.file("gcdm_logs/gcdm.log")
    errorOutput = project.layout.buildDirectory.file("gcdm_logs/gcdm-error.log")
    waitForPort = 16111
    waitForOutput = "Server started, listening on 16111"
    dependsOn(tasks.testClasses)
  }

tasks.withType<Test> { dependsOn(startDaemon) }
