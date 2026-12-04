package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.featureflags.domain.usecase.EvaluateFeatureFlagsUseCase
import com.mercadopago.sdk.featureflags.domain.usecase.GetFeatureFlagUseCase
import com.mercadopago.sdk.network.api.ApiClient

private const val BLANK_PUBLIC_KEY_MESSAGE = "The public key must not be blank"

/**
 * Values of the feature flags of the Mercado Pago SDKs for one session.
 *
 * The session is the life of the instance: the first value of each flag is kept and does not change until the
 * instance is closed. Create one instance when the SDK starts, with [Builder], and close it when the SDK ends.
 */
@InternalMercadoPagoApi
public class FeatureFlags internal constructor(
    private val getFeatureFlagUseCase: GetFeatureFlagUseCase,
    private val evaluateFeatureFlagsUseCase: EvaluateFeatureFlagsUseCase,
    internal val apiClient: ApiClient,
) {

    /**
     * Returns whether the feature flag is on for the site of the public key and the platform.
     *
     * The first value of the session is returned without a new query. Otherwise the API is queried once, with a time
     * limit of 1.5 seconds. Any failure, such as no connection, the time limit or a request rejected by the API, returns
     * [FeatureFlag.defaultValue], which is kept for the rest of the session. This function never throws.
     *
     * @param featureFlag Flag to read, with its default value.
     */
    public suspend fun isActive(featureFlag: FeatureFlag): Boolean = getFeatureFlagUseCase.isActive(featureFlag = featureFlag)

    /**
     * Returns the values of several feature flags for the site of the public key and the platform, by flag name.
     *
     * Flags that already have a value in the session return it without a new query. The others are queried in a
     * single request, with a time limit of 1.5 seconds. Any failure, such as no connection, the time limit, a request
     * rejected by the API or a flag missing from the answer, returns [FeatureFlag.defaultValue] for that flag, which is
     * kept for the rest of the session. Call it once when the SDK starts, so the next [isActive] calls for one flag make no
     * new query. The API accepts up to 10 names per request. This function never throws.
     *
     * @param featureFlags Flags to read, with their default values.
     * @return The value of every requested flag, by [FeatureFlag.name].
     */
    public suspend fun isActive(featureFlags: List<FeatureFlag>): Map<String, Boolean> =
        evaluateFeatureFlagsUseCase.isActive(featureFlags = featureFlags)

    /**
     * Releases the network resources. The instance must not be used after this call.
     */
    public fun close() {
        apiClient.close()
    }

    /**
     * Builds a [FeatureFlags] instance for an SDK.
     *
     * Example:
     * ```
     * val featureFlags = FeatureFlags.Builder(publicKey = "...").build()
     * ```
     *
     * @param publicKey Public key of the integration, sent only in a header.
     */
    public class Builder(private val publicKey: String) {

        /**
         * Creates the [FeatureFlags] instance.
         * @throws IllegalArgumentException if the public key is blank.
         */
        public fun build(): FeatureFlags {
            require(publicKey.isNotBlank()) { BLANK_PUBLIC_KEY_MESSAGE }
            return createFeatureFlags(publicKey = publicKey)
        }
    }
}
