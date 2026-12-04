package com.mercadopago.sdk.featureflags.data

import com.mercadopago.sdk.featureflags.FeatureFlag
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// runCurrent controla a ordem das corrotinas no teste de leituras ao mesmo tempo.
@OptIn(ExperimentalCoroutinesApi::class)
internal class FeatureFlagSessionStoreTest {

    private val featureFlag = FeatureFlag(name = "sdk_core_migration", defaultValue = false)
    private val onByDefault = FeatureFlag(name = "sdk_on_by_default", defaultValue = true)

    @Test
    fun `given a fetched value when the flag is read again then the session value is kept without a new fetch`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        var fetches = 0
        featureFlagSessionStore.value(featureFlag) { fetches++; true }

        // When
        val value = featureFlagSessionStore.value(featureFlag) { fetches++; false }

        // Then
        assertTrue(value)
        assertEquals(1, fetches)
    }

    @Test
    fun `given two reads at the same time when the answers differ then both get the first saved value`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        val firstResponse = CompletableDeferred<Boolean>()
        val secondResponse = CompletableDeferred<Boolean>()
        val first = async { featureFlagSessionStore.value(featureFlag) { firstResponse.await() } }
        val second = async { featureFlagSessionStore.value(featureFlag) { secondResponse.await() } }
        runCurrent()

        // When
        firstResponse.complete(true)
        runCurrent()
        secondResponse.complete(false)

        // Then
        assertTrue(first.await())
        assertTrue(second.await())
    }

    @Test
    fun `given a fetch slower than the time limit when the flag is read then the default value is kept for the session`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()

        // When
        val value = featureFlagSessionStore.value(onByDefault) { delay(1_501); false }
        val sessionValue = featureFlagSessionStore.value(onByDefault) { false }

        // Then
        assertTrue(value)
        assertTrue(sessionValue)
    }

    @Test
    fun `given a fetch faster than the time limit when the flag is read then the fetched value is used`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()

        // When
        val value = featureFlagSessionStore.value(featureFlag) { delay(1_499); true }

        // Then
        assertTrue(value)
    }

    @Test
    fun `given a failed fetch when the flag is read then the default value is kept for the session`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()

        // When
        val value = featureFlagSessionStore.value(onByDefault) { null }
        val sessionValue = featureFlagSessionStore.value(onByDefault) { false }

        // Then
        assertTrue(value)
        assertTrue(sessionValue)
    }

    @Test
    fun `given names read together when the fetch answers then every name gets its value in one fetch`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        val fetchedNames = mutableListOf<List<String>>()

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag, onByDefault)) { names ->
            fetchedNames += names
            mapOf(featureFlag.name to true, onByDefault.name to false)
        }

        // Then
        assertEquals(listOf(listOf(featureFlag.name, onByDefault.name)), fetchedNames)
        assertEquals(mapOf(featureFlag.name to true, onByDefault.name to false), values)
    }

    @Test
    fun `given a partial response when names are read together then a missing name keeps the default value`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag, onByDefault)) { mapOf(featureFlag.name to true) }

        // Then
        assertEquals(mapOf(featureFlag.name to true, onByDefault.name to true), values)
    }

    @Test
    fun `given a batch fetch slower than the time limit when names are read together then the default values are used`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag, onByDefault)) { names ->
            delay(1_501)
            names.associateWith { !it.endsWith("default") }
        }

        // Then
        assertEquals(mapOf(featureFlag.name to false, onByDefault.name to true), values)
    }

    @Test
    fun `given names read together when one of them is read alone then it is not fetched again`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        featureFlagSessionStore.values(listOf(featureFlag)) { mapOf(featureFlag.name to true) }
        var fetches = 0

        // When
        val value = featureFlagSessionStore.value(featureFlag) { fetches++; false }

        // Then
        assertTrue(value)
        assertEquals(0, fetches)
    }

    @Test
    fun `given a name already in the session when names are read together then only the others are fetched`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        featureFlagSessionStore.value(featureFlag) { true }
        val fetchedNames = mutableListOf<List<String>>()

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag, onByDefault)) { names ->
            fetchedNames += names
            names.associateWith { false }
        }

        // Then
        assertEquals(listOf(listOf(onByDefault.name)), fetchedNames)
        assertEquals(mapOf(featureFlag.name to true, onByDefault.name to false), values)
    }

    @Test
    fun `given every name already in the session when names are read together then nothing is fetched`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        featureFlagSessionStore.value(featureFlag) { true }
        var fetches = 0

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag)) { fetches++; emptyMap() }

        // Then
        assertEquals(mapOf(featureFlag.name to true), values)
        assertEquals(0, fetches)
    }

    @Test
    fun `given a repeated name when names are read together then it is fetched once`() = runTest {
        // Given
        val featureFlagSessionStore = FeatureFlagSessionStore()
        val fetchedNames = mutableListOf<List<String>>()

        // When
        val values = featureFlagSessionStore.values(listOf(featureFlag, featureFlag)) { names ->
            fetchedNames += names
            names.associateWith { true }
        }

        // Then
        assertEquals(listOf(listOf(featureFlag.name)), fetchedNames)
        assertEquals(mapOf(featureFlag.name to true), values)
    }
}
