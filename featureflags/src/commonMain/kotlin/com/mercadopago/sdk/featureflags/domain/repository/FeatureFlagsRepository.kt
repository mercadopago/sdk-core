package com.mercadopago.sdk.featureflags.domain.repository

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError

internal interface FeatureFlagsRepository {
    suspend fun getFeatureFlag(featureFlagName: String): MPResult<Boolean, MPResultError>

    suspend fun evaluateFeatureFlags(featureFlagNames: List<String>): MPResult<Map<String, Boolean>, MPResultError>
}
