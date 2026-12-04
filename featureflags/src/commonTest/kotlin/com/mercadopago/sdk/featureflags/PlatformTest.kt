package com.mercadopago.sdk.featureflags

import kotlin.test.Test
import kotlin.test.assertTrue

internal class PlatformTest {

    @Test
    fun `given any target when platformName is called then it returns a platform the server accepts`() {
        // Given
        val acceptedPlatforms = setOf("android", "ios")

        // When
        val name = platformName()

        // Then
        assertTrue(name in acceptedPlatforms)
    }
}
