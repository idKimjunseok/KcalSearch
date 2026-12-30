package com.black.kcalsearch.ui.viewmodel

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UntilTodayTest {
    @Test
    fun `future slots are dropped but empty past days stay`() {
        assertThat(listOf(500f, 0f, 0f, 0f).untilToday(elapsedCount = 3))
            .containsExactly(500f, 0f, 0f)
            .inOrder()
    }

    @Test
    fun `records saved on a future date are kept`() {
        assertThat(listOf(500f, 0f, 700f, 0f).untilToday(elapsedCount = 1))
            .containsExactly(500f, 0f, 700f)
            .inOrder()
    }
}
