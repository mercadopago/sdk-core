package com.mercadopago.sdk.featureflags.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class EvaluateRequestDto(
    val names: List<String>,
)
