package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.featureflags.data.remote.datasource.FeatureFlagsRemoteDataSource
import com.mercadopago.sdk.featureflags.data.repository.FeatureFlagsRepositoryImpl
import com.mercadopago.sdk.featureflags.domain.repository.FeatureFlagsRepository
import com.mercadopago.sdk.featureflags.service.FeatureFlagsService
import com.mercadopago.sdk.network.api.ApiClient

internal fun createFeatureFlagsRepository(apiClient: ApiClient): FeatureFlagsRepository {
    val featureFlagsService = FeatureFlagsService(apiClient = apiClient)
    return FeatureFlagsRepositoryImpl(
        remoteDataSource = FeatureFlagsRemoteDataSource(featureFlagsService = featureFlagsService),
    )
}
