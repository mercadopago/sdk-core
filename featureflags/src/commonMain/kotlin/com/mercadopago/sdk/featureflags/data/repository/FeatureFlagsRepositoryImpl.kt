package com.mercadopago.sdk.featureflags.data.repository

import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.featureflags.data.remote.datasource.FeatureFlagsRemoteDataSource
import com.mercadopago.sdk.featureflags.domain.repository.FeatureFlagsRepository

internal class FeatureFlagsRepositoryImpl(
    private val remoteDataSource: FeatureFlagsRemoteDataSource,
) : FeatureFlagsRepository {

    override suspend fun getFeatureFlag(featureFlagName: String): MPResult<Boolean, MPResultError> =
        when (val result = remoteDataSource.getFeatureFlagStatus(featureFlagName = featureFlagName)) {
            is MPResult.Success -> MPResult.Success(result.data.isActive)
            is MPResult.Failure -> result
        }

    override suspend fun evaluateFeatureFlags(featureFlagNames: List<String>): MPResult<Map<String, Boolean>, MPResultError> =
        when (val result = remoteDataSource.evaluateFeatureFlags(featureFlagNames = featureFlagNames)) {
            is MPResult.Success -> MPResult.Success(result.data.flags)
            is MPResult.Failure -> result
        }
}
