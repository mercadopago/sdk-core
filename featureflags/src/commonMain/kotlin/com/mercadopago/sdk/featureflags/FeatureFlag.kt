package com.mercadopago.sdk.featureflags

import com.mercadopago.sdk.common.InternalMercadoPagoApi

/**
 * Feature flag queried by the Mercado Pago SDKs.
 *
 * @property name Name of the flag, as registered in the Mercado Pago feature flags.
 * @property defaultValue Value used for the whole session when the flag cannot be queried, such as without
 * connection, after the time limit or when the API rejects the request.
 */
@InternalMercadoPagoApi
public class FeatureFlag(
    public val name: String,
    public val defaultValue: Boolean,
)
