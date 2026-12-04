package com.mercadopago.sdk.featureflags.data

import com.mercadopago.sdk.featureflags.FeatureFlag
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

private const val TIMEOUT_MILLIS = 1_500L

internal class FeatureFlagSessionStore(
    private val timeoutMillis: Long = TIMEOUT_MILLIS,
) {

    private val mutex = Mutex()
    private val sessionValues = mutableMapOf<String, Boolean>()

    suspend fun value(featureFlag: FeatureFlag, fetch: suspend () -> Boolean?): Boolean {
        mutex.withLock { sessionValues[featureFlag.name] }?.let { return it }
        val value = withTimeoutOrNull(timeoutMillis) { fetch() } ?: featureFlag.defaultValue
        return mutex.withLock { sessionValues.getOrPut(featureFlag.name) { value } }
    }

    suspend fun values(
        featureFlags: List<FeatureFlag>,
        fetch: suspend (List<String>) -> Map<String, Boolean>?,
    ): Map<String, Boolean> {
        val pendingNames = mutex.withLock { featureFlags.map { it.name }.distinct().filter { it !in sessionValues } }
        val fetched = if (pendingNames.isEmpty()) null else withTimeoutOrNull(timeoutMillis) { fetch(pendingNames) }
        return mutex.withLock {
            featureFlags.associate { featureFlag ->
                featureFlag.name to sessionValues.getOrPut(featureFlag.name) {
                    fetched?.get(featureFlag.name) ?: featureFlag.defaultValue
                }
            }
        }
    }
}
