/*
 * Copyright (c) 2020-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.unidata.util.test.category;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * A marker to be used with JUnit 5 tags to indicate that a test method or test class requires access to a
 * resource that is only accessible on the UCAR network in order to complete successfully.
 *
 * To enable these tests, set the ucarNetworkAvailable system property, for example
 *
 * ./gradlew -DucarNetworkAvailable=true :cdm:cdm-s3:test --tests ucar.unidata.io.s3.TestS3Read
 *
 * See gradle/root/testing.gradle
 *
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("ucar.unidata.util.test.category.NeedsUcarNetwork")
public @interface NeedsUcarNetwork {

}
