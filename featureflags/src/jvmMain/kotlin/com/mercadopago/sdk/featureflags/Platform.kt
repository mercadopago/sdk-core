package com.mercadopago.sdk.featureflags

// O servidor aceita android, ios e web no X-Platform, e jvm não. A JVM só roda o :sample e os testes, então usa android.
internal actual fun platformName(): String = "android"
