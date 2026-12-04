package com.mercadopago.sdk.featureflags.domain.usecase

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.data.FeatureFlagSessionStore
import com.mercadopago.sdk.featureflags.domain.repository.FeatureFlagsRepository

internal class EvaluateFeatureFlagsUseCase(
    private val featureFlagsRepository: FeatureFlagsRepository,
    private val featureFlagSessionStore: FeatureFlagSessionStore,
) {
    suspend fun isActive(featureFlags: List<FeatureFlag>): Map<String, Boolean> =
        featureFlagSessionStore.values(featureFlags) { featureFlagNames ->
            (featureFlagsRepository.evaluateFeatureFlags(featureFlagNames = featureFlagNames) as? MPResult.Success)?.data
        }
}
