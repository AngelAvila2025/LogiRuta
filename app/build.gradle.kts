plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "mx.logiruta.app"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
        targetSdk = 35
        // La version se puede cambiar desde la linea de comandos o desde el CI:
        // ./gradlew assembleClienteRelease -PversionName=1.0.1 -PversionCode=2
        versionCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("versionName") as String?) ?: "1.0.0"
    }

    // Dos aplicaciones distintas a partir del mismo codigo base
    flavorDimensions += "app"
    productFlavors {
        create("conductor") {
            dimension = "app"
            applicationId = "mx.logiruta.conductor"   // distribucion interna
        }
        create("cliente") {
            dimension = "app"
            applicationId = "mx.logiruta.cliente"     // distribucion publica
        }
    }

    // Firma de produccion: solo se usa si el CI (o tu computadora) define estas variables.
    signingConfigs {
        create("produccion") {
            val ruta = System.getenv("KEYSTORE_FILE")
            if (ruta != null) {
                storeFile = file(ruta)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Sin keystore de produccion se firma con la llave debug para poder instalar el APK en pruebas.
            signingConfig = if (System.getenv("KEYSTORE_FILE") != null) {
                signingConfigs.getByName("produccion")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")

    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
