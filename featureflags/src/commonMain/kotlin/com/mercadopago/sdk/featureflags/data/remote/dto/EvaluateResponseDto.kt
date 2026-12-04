package com.mercadopago.sdk.featureflags.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class EvaluateResponseDto(
    val flags: Map<String, Boolean>,
)
