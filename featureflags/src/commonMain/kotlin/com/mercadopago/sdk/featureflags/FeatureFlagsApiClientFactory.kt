package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.network.api.ApiClient

internal fun interface FeatureFlagsApiClientFactory {
    fun create(defaultHeaders: Map<String, String>): ApiClient
}
