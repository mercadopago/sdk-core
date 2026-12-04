package com.mercadopago.sdk.featureflags.domain.usecase

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.data.FeatureFlagSessionStore
import com.mercadopago.sdk.featureflags.domain.repository.FeatureFlagsRepository

internal class GetFeatureFlagUseCase(
    private val featureFlagsRepository: FeatureFlagsRepository,
    private val featureFlagSessionStore: FeatureFlagSessionStore,
) {
    suspend fun isActive(featureFlag: FeatureFlag): Boolean =
        featureFlagSessionStore.value(featureFlag) {
            (featureFlagsRepository.getFeatureFlag(featureFlagName = featureFlag.name) as? MPResult.Success)?.data
        }
}
