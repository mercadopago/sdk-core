package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.data.remote.dto.EvaluateResponseDto
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class IsActiveFeatureFlagsTest {

    private val coreMigration = FeatureFlag(name = "sdk_core_migration", defaultValue = false)
    private val onByDefault = FeatureFlag(name = "sdk_on_by_default", defaultValue = true)

    private fun featureFlags(apiClient: FakeApiClient) = createFeatureFlags(
        publicKey = "TEST-public-key",
        featureFlagsApiClientFactory = FeatureFlagsApiClientFactory { apiClient },
    )

    @Test
    fun `given values from the server when isActive is called with a list then it returns them in one request`() = runTest {
        // Given
        val flags = mapOf(coreMigration.name to true, onByDefault.name to false)
        val apiClient = FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = flags)))

        // When
        val values = featureFlags(apiClient).isActive(listOf(coreMigration, onByDefault))

        // Then
        assertEquals(flags, values)
        assertEquals(1, apiClient.requests.size)
    }

    @Test
    fun `given a flag missing from the answer when isActive is called with a list then it gets the default value`() = runTest {
        // Given
        val apiClient = FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = mapOf(coreMigration.name to true))))

        // When
        val values = featureFlags(apiClient).isActive(listOf(coreMigration, onByDefault))

        // Then
        assertEquals(mapOf(coreMigration.name to true, onByDefault.name to true), values)
    }

    @Test
    fun `given no connection when isActive is called with a list then every flag gets the default value`() = runTest {
        // Given
        val apiClient = FakeApiClient()

        // When
        val values = featureFlags(apiClient).isActive(listOf(coreMigration, onByDefault))

        // Then
        assertEquals(mapOf(coreMigration.name to false, onByDefault.name to true), values)
    }

    @Test
    fun `given the server rejects the request when isActive is called with a list then every flag gets the default value`() =
        runTest {
            // Given
            val apiClient = FakeApiClient(
                MPResult.Failure(MPResultError.Api(httpStatus = 400, code = "bad_request", message = "too many names")),
            )

            // When
            val values = featureFlags(apiClient).isActive(listOf(coreMigration, onByDefault))

            // Then
            assertEquals(mapOf(coreMigration.name to false, onByDefault.name to true), values)
        }

    @Test
    fun `given evaluated flags when isActive is called for one flag then it makes no new request`() = runTest {
        // Given
        val apiClient = FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = mapOf(coreMigration.name to true))))
        val featureFlags = featureFlags(apiClient)
        featureFlags.isActive(listOf(coreMigration))

        // When
        val value = featureFlags.isActive(coreMigration)

        // Then
        assertEquals(true, value)
        assertEquals(1, apiClient.requests.size)
    }

    @Test
    fun `given flags already in the session when isActive is called with a list again then it makes no new request`() =
        runTest {
            // Given
            val apiClient = FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = mapOf(coreMigration.name to true))))
            val featureFlags = featureFlags(apiClient)
            featureFlags.isActive(listOf(coreMigration))

            // When
            val values = featureFlags.isActive(listOf(coreMigration))

            // Then
            assertEquals(mapOf(coreMigration.name to true), values)
            assertEquals(1, apiClient.requests.size)
        }
}
