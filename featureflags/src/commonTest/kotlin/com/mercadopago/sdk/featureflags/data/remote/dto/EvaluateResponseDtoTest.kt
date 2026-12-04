package com.mercadopago.sdk.featureflags.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalSerializationApi::class)
internal class EvaluateResponseDtoTest {

    // Same flags as NETWORK_JSON in :network (internal to that module).
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        namingStrategy = JsonNamingStrategy.SnakeCase
    }

    @Test
    fun `given a flags payload with an extra field when decoded then it returns the values by name`() {
        // Given
        val payload = """{"flags":{"sdk_core_migration":true,"sdk_other":false},"extra":"ignored"}"""

        // When
        val evaluateResponseDto = json.decodeFromString(EvaluateResponseDto.serializer(), payload)

        // Then
        assertEquals(
            EvaluateResponseDto(flags = mapOf("sdk_core_migration" to true, "sdk_other" to false)),
            evaluateResponseDto,
        )
    }

    @Test
    fun `given an empty flags payload when decoded then it returns an empty map`() {
        // Given
        val payload = """{"flags":{}}"""

        // When
        val evaluateResponseDto = json.decodeFromString(EvaluateResponseDto.serializer(), payload)

        // Then
        assertEquals(EvaluateResponseDto(flags = emptyMap()), evaluateResponseDto)
    }
}
