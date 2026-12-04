package com.mercadopago.sdk.featureflags.domain.usecase

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.domain.repository.FeatureFlagsRepository

internal class FakeFeatureFlagsRepository(
    private val getFeatureFlagResult: MPResult<Boolean, MPResultError> =
        MPResult.Failure(MPResultError.Validation(message = "not configured")),
    private val evaluateFeatureFlagsResult: MPResult<Map<String, Boolean>, MPResultError> =
        MPResult.Failure(MPResultError.Validation(message = "not configured")),
) : FeatureFlagsRepository {

    val getFeatureFlagCalls = mutableListOf<String>()
    val evaluateFeatureFlagsCalls = mutableListOf<List<String>>()

    override suspend fun getFeatureFlag(featureFlagName: String): MPResult<Boolean, MPResultError> {
        getFeatureFlagCalls += featureFlagName
        return getFeatureFlagResult
    }

    override suspend fun evaluateFeatureFlags(featureFlagNames: List<String>): MPResult<Map<String, Boolean>, MPResultError> {
        evaluateFeatureFlagsCalls += featureFlagNames
        return evaluateFeatureFlagsResult
    }
}
