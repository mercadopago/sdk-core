package com.mercadopago.sdk.featureflags.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalSerializationApi::class)
internal class FeatureFlagStatusDtoTest {

    // Same flags as NETWORK_JSON in :network (internal to that module).
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        namingStrategy = JsonNamingStrategy.SnakeCase
    }

    @Test
    fun `given an active flag payload with an extra field when decoded then it returns the status`() {
        // Given
        val payload = """{"is_active":true,"extra":"ignored"}"""

        // When
        val featureFlagStatusDto = json.decodeFromString(FeatureFlagStatusDto.serializer(), payload)

        // Then
        assertEquals(FeatureFlagStatusDto(isActive = true), featureFlagStatusDto)
    }

    @Test
    fun `given an inactive flag payload when decoded then it returns the status`() {
        // Given
        val payload = """{"is_active":false}"""

        // When
        val featureFlagStatusDto = json.decodeFromString(FeatureFlagStatusDto.serializer(), payload)

        // Then
        assertEquals(FeatureFlagStatusDto(isActive = false), featureFlagStatusDto)
    }
}
