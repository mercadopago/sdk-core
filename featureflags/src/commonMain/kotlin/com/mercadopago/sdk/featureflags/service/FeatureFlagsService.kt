package com.mercadopago.sdk.featureflags.service

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.data.remote.dto.EvaluateRequestDto
import com.mercadopago.sdk.featureflags.data.remote.dto.EvaluateResponseDto
import com.mercadopago.sdk.featureflags.data.remote.dto.FeatureFlagStatusDto
import com.mercadopago.sdk.network.api.ApiBody
import com.mercadopago.sdk.network.api.ApiClient
import com.mercadopago.sdk.network.api.ApiMethod
import com.mercadopago.sdk.network.api.ApiRequest

private const val CHO_OFF_API = "cho-off"
private const val VERSION = "v1"
private const val FEATURE_FLAGS_PATH = "$CHO_OFF_API/$VERSION/feature_flags"
private const val EVALUATE_PATH = "$FEATURE_FLAGS_PATH/evaluate"
private const val NAME_PARAMETER = "name"

internal class FeatureFlagsService(
    private val apiClient: ApiClient,
) {
    suspend fun getFeatureFlagStatus(featureFlagName: String): MPResult<FeatureFlagStatusDto, MPResultError> =
        apiClient.execute(
            ApiRequest(
                method = ApiMethod.GET,
                path = FEATURE_FLAGS_PATH,
                responseDeserializer = FeatureFlagStatusDto.serializer(),
                queryParameters = mapOf(NAME_PARAMETER to featureFlagName),
            ),
        )

    suspend fun evaluateFeatureFlags(featureFlagNames: List<String>): MPResult<EvaluateResponseDto, MPResultError> =
        apiClient.execute(
            ApiRequest(
                method = ApiMethod.POST,
                path = EVALUATE_PATH,
                responseDeserializer = EvaluateResponseDto.serializer(),
                body = ApiBody(value = EvaluateRequestDto(names = featureFlagNames), serializer = EvaluateRequestDto.serializer()),
            ),
        )
}
