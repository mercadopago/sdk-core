package com.mercadopago.sdk.featureflags.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalSerializationApi::class)
internal class EvaluateRequestDtoTest {

    // Same flags as NETWORK_JSON in :network (internal to that module).
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        namingStrategy = JsonNamingStrategy.SnakeCase
    }

    @Test
    fun `given flag names when encoded then it sends the names array`() {
        // Given
        val evaluateRequestDto = EvaluateRequestDto(names = listOf("sdk_core_migration", "sdk_other"))

        // When
        val payload = json.encodeToString(EvaluateRequestDto.serializer(), evaluateRequestDto)

        // Then
        assertEquals("""{"names":["sdk_core_migration","sdk_other"]}""", payload)
    }
}
