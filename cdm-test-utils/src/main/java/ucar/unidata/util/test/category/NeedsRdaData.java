/*
 * Copyright (c) 1998-2018 John Caron and University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */
package ucar.unidata.util.test.category;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * A marker to be used with JUnit 5 tags to indicate that a test method or test class requires access to
 * RDA Data.
 *
 * To enable these tests, set the rdaDataAvailable system property, for example
 *
 * ./gradlew -DrdaDataAvailable=true :cdm-test:test --tests ucar.nc2.ft.coverage.TestGribCoverageOrth
 *
 * See gradle/root/testing.gradle
 *
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("ucar.unidata.util.test.category.NeedsRdaData")
public @interface NeedsRdaData {
}
