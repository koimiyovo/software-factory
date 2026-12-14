package com.kyovo.template.domain.model.app

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class AppVersionTest {
    @Test
    fun `given a version surrounded by spaces when creating the app version then the spaces are removed`() {
        // Given
        val raw = "  1.2.0  "

        // When
        val name = AppVersion(raw)

        // Then
        assertThat(name.value).isEqualTo("1.2.0")
    }

    @Test
    fun `given a blank version when creating the app version then it is rejected`() {
        // Given
        val raw = "   "

        // When
        val creation = { AppVersion(raw) }

        // Then
        assertThatThrownBy { creation() }.isInstanceOf(BlankAppVersionException::class.java)
    }
}
