package com.mercadopago.sdk.featureflags.domain.usecase

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.data.FeatureFlagSessionStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class EvaluateFeatureFlagsUseCaseTest {

    private val coreMigration = FeatureFlag(name = "sdk_core_migration", defaultValue = false)
    private val onByDefault = FeatureFlag(name = "sdk_on_by_default", defaultValue = true)

    private fun createUseCase(featureFlagsRepository: FakeFeatureFlagsRepository) = EvaluateFeatureFlagsUseCase(
        featureFlagsRepository = featureFlagsRepository,
        featureFlagSessionStore = FeatureFlagSessionStore(),
    )

    @Test
    fun `given values from the repository when isActive is called then it asks for every name in one call`() = runTest {
        // Given
        val featureFlagsRepository = FakeFeatureFlagsRepository(
            evaluateFeatureFlagsResult = MPResult.Success(mapOf(coreMigration.name to true, onByDefault.name to false)),
        )

        // When
        val values = createUseCase(featureFlagsRepository).isActive(featureFlags = listOf(coreMigration, onByDefault))

        // Then
        assertEquals(mapOf(coreMigration.name to true, onByDefault.name to false), values)
        assertEquals(listOf(listOf(coreMigration.name, onByDefault.name)), featureFlagsRepository.evaluateFeatureFlagsCalls)
    }

    @Test
    fun `given a repository failure when isActive is called then every flag gets the default value`() = runTest {
        // Given
        val featureFlagsRepository = FakeFeatureFlagsRepository(
            evaluateFeatureFlagsResult = MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.TIMEOUT)),
        )

        // When
        val values = createUseCase(featureFlagsRepository).isActive(featureFlags = listOf(coreMigration, onByDefault))

        // Then
        assertEquals(mapOf(coreMigration.name to false, onByDefault.name to true), values)
    }
}
