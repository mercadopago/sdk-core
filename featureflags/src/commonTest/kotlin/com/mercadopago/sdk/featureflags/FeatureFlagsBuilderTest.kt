package com.mercadopago.sdk.featureflags

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

internal class FeatureFlagsBuilderTest {

    @Test
    fun `given a public key when created then the client gets the public key and platform headers`() {
        // Given
        val apiClient = FakeApiClient()
        var receivedHeaders: Map<String, String>? = null
        val featureFlagsApiClientFactory = FeatureFlagsApiClientFactory { defaultHeaders ->
            receivedHeaders = defaultHeaders
            apiClient
        }

        // When
        val featureFlags = createFeatureFlags(
            publicKey = "TEST-public-key",
            featureFlagsApiClientFactory = featureFlagsApiClientFactory,
        )

        // Then
        assertEquals(mapOf("X-Public-Key" to "TEST-public-key", "X-Platform" to platformName()), receivedHeaders)
        assertSame(apiClient, featureFlags.apiClient)
    }

    @Test
    fun `given a created instance when close is called then the client is closed`() {
        // Given
        val apiClient = FakeApiClient()
        val featureFlags = createFeatureFlags(
            publicKey = "TEST-public-key",
            featureFlagsApiClientFactory = FeatureFlagsApiClientFactory { apiClient },
        )

        // When
        featureFlags.close()

        // Then
        assertTrue(apiClient.closed)
    }

    @Test
    fun `given a blank public key when build is called then it fails`() {
        // Given
        val builder = FeatureFlags.Builder(publicKey = " ")

        // When
        val thrown = assertFailsWith<IllegalArgumentException> { builder.build() }

        // Then
        assertEquals("The public key must not be blank", thrown.message)
    }

    @Test
    fun `given a public key when build is called then the instance is created and can be closed`() {
        // Given
        val builder = FeatureFlags.Builder(publicKey = "TEST-public-key")

        // When
        val featureFlags = builder.build()

        // Then
        featureFlags.close()
    }
}
