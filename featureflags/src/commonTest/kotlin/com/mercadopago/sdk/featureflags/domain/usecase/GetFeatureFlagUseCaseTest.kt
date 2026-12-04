package com.mercadopago.sdk.featureflags.domain.usecase

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.data.FeatureFlagSessionStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class GetFeatureFlagUseCaseTest {

    private val featureFlag = FeatureFlag(name = "sdk_core_migration", defaultValue = true)

    private fun createUseCase(featureFlagsRepository: FakeFeatureFlagsRepository) = GetFeatureFlagUseCase(
        featureFlagsRepository = featureFlagsRepository,
        featureFlagSessionStore = FeatureFlagSessionStore(),
    )

    @Test
    fun `given a value from the repository when isActive is called then it returns the value for the flag name`() = runTest {
        // Given
        val featureFlagsRepository = FakeFeatureFlagsRepository(getFeatureFlagResult = MPResult.Success(false))

        // When
        val value = createUseCase(featureFlagsRepository).isActive(featureFlag = featureFlag)

        // Then
        assertFalse(value)
        assertEquals(listOf(featureFlag.name), featureFlagsRepository.getFeatureFlagCalls)
    }

    @Test
    fun `given a repository failure when isActive is called then it returns the default value`() = runTest {
        // Given
        val featureFlagsRepository = FakeFeatureFlagsRepository(
            getFeatureFlagResult = MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.NO_CONNECTION)),
        )

        // When
        val value = createUseCase(featureFlagsRepository).isActive(featureFlag = featureFlag)

        // Then
        assertTrue(value)
    }
}
