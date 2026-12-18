/*
 * Copyright (c) 2014-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.unidata.util.test.category;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * A marker to be used with JUnit 5 tags to indicate that a test method or test class takes a long time to run.
 * We'll want to avoid running such tests after every commit; instead just run them once-a-night or so.
 *
 * To enable these tests, set the runSlowTests system property, for example
 *
 * ./gradlew -DrunSlowTests=true :subproject:test
 *
 * See gradle/root/testing.gradle
 *
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("ucar.unidata.util.test.category.Slow")
public @interface Slow {
}
