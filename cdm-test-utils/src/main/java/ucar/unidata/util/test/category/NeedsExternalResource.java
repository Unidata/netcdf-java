/*
 * Copyright (c) 2015-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.unidata.util.test.category;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * A marker to be used with JUnit 5 tags to indicate that a test method or test class requires access to an
 * external resource in order to complete successfully. Most commonly, these are remote THREDDS servers.
 *
 * @author cwardgar
 * @since 2015-10-12
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("ucar.unidata.util.test.category.NeedsExternalResource")
public @interface NeedsExternalResource {
}
