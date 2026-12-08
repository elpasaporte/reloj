import java.util.Properties

plugins {
    id("reloj.android.application")
    id("reloj.android.compose")
}

/**
 * Release signing material, from a gitignored `keystore.properties` at the repo
 * root or, in CI, from the environment (the same variables as pasaporte-android's
 * release workflow). It must be pasaporte-android's key: the Data Layer only
 * delivers messages between apps with the same application id and the same
 * certificate. Without it the release build falls back to the debug key, which
 * is only good for checking that R8 keeps what the app needs.
 */
val keystoreProperties =
    Properties().apply {
        providers
            .fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
            .asText
            .orNull
            ?.let { load(it.reader()) }
    }

fun signingValue(
    property: String,
    environment: String,
): String? = keystoreProperties.getProperty(property) ?: providers.environmentVariable(environment).orNull

android {
    namespace = "me.parham1995.reloj"

    defaultConfig {
        // pasaporte-android's id, not the namespace: see keystoreProperties above.
        applicationId = "me.parham1995.passwords"
        // pasaporte-android's scheme plus 1,000,000,000, so tienda lists the watch build above every phone build.
        versionCode = 1000000101
        versionName = "0.1.1"
    }

    signingConfigs {
        signingValue("storeFile", "PASSWORDS_KEYSTORE")?.let { store ->
            create("release") {
                storeFile = rootProject.file(store)
                storePassword = signingValue("storePassword", "PASSWORDS_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "PASSWORDS_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "PASSWORDS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // The same suffix as pasaporte-android's debug build, so the two debug builds talk to each other.
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(projects.core.totp)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.play.services.wearable)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
