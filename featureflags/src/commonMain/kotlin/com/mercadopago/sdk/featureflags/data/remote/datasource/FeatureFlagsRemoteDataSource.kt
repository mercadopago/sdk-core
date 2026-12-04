package com.mercadopago.sdk.featureflags.data.remote.datasource

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.data.remote.dto.EvaluateResponseDto
import com.mercadopago.sdk.featureflags.data.remote.dto.FeatureFlagStatusDto
import com.mercadopago.sdk.featureflags.service.FeatureFlagsService

internal class FeatureFlagsRemoteDataSource(
    private val featureFlagsService: FeatureFlagsService,
) {
    suspend fun getFeatureFlagStatus(featureFlagName: String): MPResult<FeatureFlagStatusDto, MPResultError> =
        featureFlagsService.getFeatureFlagStatus(featureFlagName = featureFlagName)

    suspend fun evaluateFeatureFlags(featureFlagNames: List<String>): MPResult<EvaluateResponseDto, MPResultError> =
        featureFlagsService.evaluateFeatureFlags(featureFlagNames = featureFlagNames)
}
