import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Consulta de feature flags das SDKs. Módulo e artefato próprios: o :core não depende dele, e só o
// XCFramework MercadoPagoCore o exporta para o iOS.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    `maven-publish`
}

kotlin {
    explicitApi()

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        publishLibraryVariants("release")
    }
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        all {
            languageSettings.optIn("com.mercadopago.sdk.common.InternalMercadoPagoApi")
        }
        commonMain.dependencies {
            api(project(":core-common"))
            implementation(project(":network"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            // Decodifica os DTOs no teste com a mesma configuração do :network.
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

android {
    namespace = "com.mercadopago.sdk.featureflags"
    compileSdk = 35

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
