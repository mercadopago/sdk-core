package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.featureflags.data.FeatureFlagSessionStore
import com.mercadopago.sdk.featureflags.domain.usecase.EvaluateFeatureFlagsUseCase
import com.mercadopago.sdk.featureflags.domain.usecase.GetFeatureFlagUseCase
import com.mercadopago.sdk.network.createApiClient

private const val PUBLIC_KEY_HEADER = "X-Public-Key"
private const val PLATFORM_HEADER = "X-Platform"

internal fun createFeatureFlags(
    publicKey: String,
    featureFlagsApiClientFactory: FeatureFlagsApiClientFactory = FeatureFlagsApiClientFactory { defaultHeaders ->
        createApiClient(defaultHeaders = { defaultHeaders })
    },
): FeatureFlags {
    val apiClient = featureFlagsApiClientFactory.create(
        defaultHeaders = mapOf(PUBLIC_KEY_HEADER to publicKey, PLATFORM_HEADER to platformName()),
    )
    val featureFlagsRepository = createFeatureFlagsRepository(apiClient = apiClient)
    val featureFlagSessionStore = FeatureFlagSessionStore()
    return FeatureFlags(
        getFeatureFlagUseCase = GetFeatureFlagUseCase(
            featureFlagsRepository = featureFlagsRepository,
            featureFlagSessionStore = featureFlagSessionStore,
        ),
        evaluateFeatureFlagsUseCase = EvaluateFeatureFlagsUseCase(
            featureFlagsRepository = featureFlagsRepository,
            featureFlagSessionStore = featureFlagSessionStore,
        ),
        apiClient = apiClient,
    )
}
