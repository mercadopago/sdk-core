package com.mercadopago.sdk.featureflags

import kotlin.test.Test
import kotlin.test.assertEquals

internal class PlatformAndroidTest {

    @Test
    fun `given the android target when platformName is called then it returns android`() {
        // Given
        val expected = "android"

        // When
        val name = platformName()

        // Then
        assertEquals(expected, name)
    }
}
