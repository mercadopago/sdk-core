package com.mercadopago.sdk.featureflags

import kotlin.test.Test
import kotlin.test.assertEquals

internal class PlatformIosTest {

    @Test
    fun `given the iOS target when platformName is called then it returns ios`() {
        // Given
        val expected = "ios"

        // When
        val name = platformName()

        // Then
        assertEquals(expected, name)
    }
}
