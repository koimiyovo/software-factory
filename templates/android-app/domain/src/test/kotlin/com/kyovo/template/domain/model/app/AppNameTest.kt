package com.kyovo.template.domain.model.app

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class AppNameTest {
    @Test
    fun `given a name surrounded by spaces when creating the app name then the spaces are removed`() {
        // Given
        val raw = "  Pantry  "

        // When
        val name = AppName(raw)

        // Then
        assertThat(name.value).isEqualTo("Pantry")
    }

    @Test
    fun `given a blank name when creating the app name then it is rejected`() {
        // Given
        val raw = "   "

        // When
        val creation = { AppName(raw) }

        // Then
        assertThatThrownBy { creation() }.isInstanceOf(BlankAppNameException::class.java)
    }
}
