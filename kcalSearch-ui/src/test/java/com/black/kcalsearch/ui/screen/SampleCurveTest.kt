package com.black.kcalsearch.ui.screen

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SampleCurveTest {
    @Test
    fun `curve passes through every knot`() {
        val knots = listOf(0.2f, 0.9f, 0f, 0.5f)

        knots.forEachIndexed { i, knot ->
            assertThat(sampleCurve(knots, i / 3f)).isWithin(1e-4f).of(knot)
        }
    }

    @Test
    fun `empty and single point curves are flat`() {
        assertThat(sampleCurve(emptyList(), 0.5f)).isEqualTo(0f)
        assertThat(sampleCurve(listOf(0.7f), 0.5f)).isEqualTo(0.7f)
    }
}
