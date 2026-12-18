/*
 * Copyright (c) 2022-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2.ft2.coverage;

import static com.google.common.truth.Truth.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ucar.ma2.DataType;
import ucar.ma2.InvalidRangeException;
import ucar.ma2.Range;
import ucar.nc2.constants.AxisType;
import ucar.nc2.ft2.coverage.CoverageCoordAxis.Spacing;
import ucar.nc2.util.Optional;

public class TestCoordAxisHelper {

  @Nested
  @TestInstance(TestInstance.Lifecycle.PER_CLASS)
  class TestCoordAxisHelperParametrized {

    public List<Object[]> getTestParameters() {
      return Arrays.asList(

          new Object[] {Spacing.regularPoint, new double[] {0.0, 10.0, 20.0, 30.0, 40.0}},
          new Object[] {Spacing.irregularPoint, new double[] {0.0, 5.0, 20.0, 30.0, 40.0}},
          new Object[] {Spacing.regularInterval, new double[] {0.0, 10.0, 20.0, 30.0, 40.0}},
          new Object[] {Spacing.contiguousInterval, new double[] {0.0, 5.0, 20.0, 30.0, 40.0}},
          new Object[] {Spacing.discontiguousInterval, new double[] {0.0, 0.0, 20.0, 30.0, 40.0, 40.0, 50.0, 50.0}}

      );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("getTestParameters")
    public void shouldSubsetAxisByRange(Spacing spacing, double[] values) throws InvalidRangeException {
      final AxisType axisType = AxisType.Time;
      final double resolution = values[1] - values[0];

      final CoverageCoordAxisBuilder coverageCoordAxisBuilder = new CoverageCoordAxisBuilder("name", "unit",
          "description", DataType.DOUBLE, axisType, null, CoverageCoordAxis.DependenceType.independent, null, spacing,
          values.length, values[0], values[values.length - 1], resolution, values, null);
      final CoverageCoordAxis1D coverageCoordAxis = new CoverageCoordAxis1D(coverageCoordAxisBuilder);
      final CoordAxisHelper coordAxisHelper = new CoordAxisHelper(coverageCoordAxis);

      final Range subsetRange = new Range(1, 3);
      final CoverageCoordAxisBuilder subsetBuilder = coordAxisHelper.subsetByIndex(subsetRange);
      assertThat(subsetBuilder).isNotNull();
      assertThat(subsetBuilder.axisType).isEqualTo(axisType);
      assertThat(subsetBuilder.startValue).isEqualTo(values[subsetRange.first()]);
      assertThat(subsetBuilder.endValue).isEqualTo(values[subsetRange.last()]);

      if (spacing == Spacing.regularPoint || spacing == Spacing.regularInterval) {
        assertThat(subsetBuilder.values).isNull();
      } else {
        assertThat(subsetBuilder.values).isNotNull();
      }
    }
  }

  @Nested
  class TestCoordAxisHelperNonParameterized {

    @Test
    public void shouldSubsetSingleValuedAxis() {
      final double[] values = new double[] {42.0};
      final double resolution = 0.0;

      final CoverageCoordAxisBuilder coverageCoordAxisBuilder = new CoverageCoordAxisBuilder("name", "unit",
          "description", DataType.DOUBLE, AxisType.Time, null, CoverageCoordAxis.DependenceType.independent, null,
          Spacing.regularPoint, values.length, values[0], values[values.length - 1], resolution, values, null);
      final CoverageCoordAxis1D coverageCoordAxis = new CoverageCoordAxis1D(coverageCoordAxisBuilder);
      final CoordAxisHelper coordAxisHelper = new CoordAxisHelper(coverageCoordAxis);

      final Optional<CoverageCoordAxisBuilder> subsetBuilder = coordAxisHelper.subset(0.0, 100.0, 1);
      assertThat(subsetBuilder.isPresent()).isTrue();
      assertThat(subsetBuilder.get().startValue).isEqualTo(values[0]);
      assertThat(subsetBuilder.get().endValue).isEqualTo(values[0]);
    }
  }
}
