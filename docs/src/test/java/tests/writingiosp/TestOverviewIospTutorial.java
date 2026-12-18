/*
 * Copyright (c) 2020-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package tests.writingiosp;

import examples.writingiosp.OverviewIospTutorial;
import org.junit.jupiter.api.Test;
import static com.google.common.truth.Truth.assertThat;

public class TestOverviewIospTutorial {
  @Test
  public void testImplementIospTutorial() {
    assertThat(OverviewIospTutorial.getIOSP()).isNotNull();
  }
}
