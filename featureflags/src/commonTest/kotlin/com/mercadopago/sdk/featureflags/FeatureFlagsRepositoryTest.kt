package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
import com.mercadopago.sdk.featureflags.data.remote.dto.EvaluateResponseDto
import com.mercadopago.sdk.featureflags.data.remote.dto.FeatureFlagStatusDto
import com.mercadopago.sdk.network.api.ApiMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class FeatureFlagsRepositoryTest {

    @Test
    fun `given an active flag when getFeatureFlag is called then it returns true`() = runTest {
        // Given
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = true))))

        // When
        val result = repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        assertEquals(MPResult.Success(true), result)
    }

    @Test
    fun `given an inactive flag when getFeatureFlag is called then it returns false`() = runTest {
        // Given
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = false))))

        // When
        val result = repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        assertEquals(MPResult.Success(false), result)
    }

    @Test
    fun `given a call when getFeatureFlag is called then it requests GET on the feature flags path`() = runTest {
        // Given
        val apiClient = FakeApiClient(MPResult.Success(FeatureFlagStatusDto(isActive = true)))
        val repository = createFeatureFlagsRepository(apiClient)

        // When
        repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        val request = apiClient.requests.single()
        assertEquals(ApiMethod.GET, request.method)
        assertEquals("cho-off/v1/feature_flags", request.path)
    }

    @Test
    fun `given an api error when getFeatureFlag is called then it returns the error`() = runTest {
        // Given
        val error = MPResultError.Api(httpStatus = 400, code = "bad_request", message = "invalid name")
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Failure(error)))

        // When
        val result = repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        assertEquals(MPResult.Failure(error), result)
    }

    @Test
    fun `given a network error when getFeatureFlag is called then it returns the error`() = runTest {
        // Given
        val error = MPResultError.Network(networkErrorType = NetworkErrorType.TIMEOUT)
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Failure(error)))

        // When
        val result = repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        assertEquals(MPResult.Failure(error), result)
    }

    @Test
    fun `given an invalid response when getFeatureFlag is called then it returns the error`() = runTest {
        // Given
        val error = MPResultError.InvalidResponse(httpStatus = 200, reason = "DECODING_FAILED")
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Failure(error)))

        // When
        val result = repository.getFeatureFlag(featureFlagName = "sdk_core_migration")

        // Then
        assertEquals(MPResult.Failure(error), result)
    }

    @Test
    fun `given flag values when evaluateFeatureFlags is called then it returns the values by name`() = runTest {
        // Given
        val flags = mapOf("sdk_core_migration" to true, "sdk_other" to false)
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = flags))))

        // When
        val result = repository.evaluateFeatureFlags(featureFlagNames = listOf("sdk_core_migration", "sdk_other"))

        // Then
        assertEquals(MPResult.Success(flags), result)
    }

    @Test
    fun `given a call when evaluateFeatureFlags is called then it requests POST on the evaluate path`() = runTest {
        // Given
        val apiClient = FakeApiClient(MPResult.Success(EvaluateResponseDto(flags = emptyMap())))
        val repository = createFeatureFlagsRepository(apiClient)

        // When
        repository.evaluateFeatureFlags(featureFlagNames = listOf("sdk_core_migration"))

        // Then
        val request = apiClient.requests.single()
        assertEquals(ApiMethod.POST, request.method)
        assertEquals("cho-off/v1/feature_flags/evaluate", request.path)
    }

    @Test
    fun `given an api error when evaluateFeatureFlags is called then it returns the error`() = runTest {
        // Given
        val error = MPResultError.Api(httpStatus = 400, code = "bad_request", message = "too many names")
        val repository = createFeatureFlagsRepository(FakeApiClient(MPResult.Failure(error)))

        // When
        val result = repository.evaluateFeatureFlags(featureFlagNames = listOf("sdk_core_migration"))

        // Then
        assertEquals(MPResult.Failure(error), result)
    }
}
