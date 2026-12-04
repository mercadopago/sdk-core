package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.data.remote.dto.FeatureFlagStatusDto
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class IsActiveFeatureFlagTest {

    private fun featureFlags(apiClient: FakeApiClient) = createFeatureFlags(
        publicKey = "TEST-public-key",
        featureFlagsApiClientFactory = FeatureFlagsApiClientFactory { apiClient },
    )

    @Test
    fun `given the server returns true when isActive is called then it returns true`() = runTest {
        // Given
        val apiClient = FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = true)))

        // When
        val value = featureFlags(apiClient).isActive(FeatureFlag(name = "sdk_core_migration", defaultValue = false))

        // Then
        assertTrue(value)
    }

    @Test
    fun `given a value already read in the session when isActive is called again then it makes no new request`() =
        runTest {
            // Given
            val apiClient = FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = true)))
            val featureFlags = featureFlags(apiClient)
            val featureFlag = FeatureFlag(name = "sdk_core_migration", defaultValue = false)
            featureFlags.isActive(featureFlag)

            // When
            val value = featureFlags.isActive(featureFlag)

            // Then
            assertTrue(value)
            assertEquals(1, apiClient.requests.size)
        }

    @Test
    fun `given no connection when isActive is called then it returns the default value for the session`() =
        runTest {
            // Given
            val apiClient = FakeApiClient()
            val featureFlags = featureFlags(apiClient)
            val featureFlag = FeatureFlag(name = "sdk_core_migration", defaultValue = true)

            // When
            val first = featureFlags.isActive(featureFlag)
            val second = featureFlags.isActive(featureFlag)

            // Then
            assertTrue(first)
            assertTrue(second)
            assertEquals(1, apiClient.requests.size)
        }

    @Test
    fun `given the server rejects the request when isActive is called then it returns the default value`() =
        runTest {
            // Given
            val apiClient = FakeApiClient(
                MPResult.Failure(MPResultError.Api(httpStatus = 400, code = "bad_request", message = "invalid name")),
            )

            // When
            val value = featureFlags(apiClient).isActive(FeatureFlag(name = "invalid name", defaultValue = true))

            // Then
            assertTrue(value)
        }

    @Test
    fun `given the server returns false for a name outside the sdk prefix when isActive is called then it returns false`() =
        runTest {
            // Given
            val apiClient = FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = false)))

            // When
            val value = featureFlags(apiClient).isActive(FeatureFlag(name = "other_flag", defaultValue = true))

            // Then
            assertFalse(value)
        }
}
