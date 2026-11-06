plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.codephrex.chirp"
    compileSdk = 35

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        val chirpApiBaseUrl = providers.gradleProperty("CHIRP_API_BASE_URL").orElse("").get()
        val googleServerClientId = providers.gradleProperty("CHIRP_GOOGLE_SERVER_CLIENT_ID").orElse("").get()
        val facebookAppId = providers.gradleProperty("CHIRP_FACEBOOK_APP_ID").orElse("").get()
        val facebookClientToken = providers.gradleProperty("CHIRP_FACEBOOK_CLIENT_TOKEN").orElse("").get()
        val telegramClientId = providers.gradleProperty("CHIRP_TELEGRAM_CLIENT_ID").orElse("").get()
        val telegramRedirectUri = providers.gradleProperty("CHIRP_TELEGRAM_REDIRECT_URI").orElse("chirp://auth/telegram/callback").get()
        buildConfigField("String", "CHIRP_API_BASE_URL", "\"$chirpApiBaseUrl\"")
        buildConfigField("String", "CHIRP_GOOGLE_SERVER_CLIENT_ID", "\"$googleServerClientId\"")
        buildConfigField("String", "CHIRP_FACEBOOK_APP_ID", "\"$facebookAppId\"")
        buildConfigField("String", "CHIRP_FACEBOOK_CLIENT_TOKEN", "\"$facebookClientToken\"")
        buildConfigField("String", "CHIRP_TELEGRAM_CLIENT_ID", "\"$telegramClientId\"")
        buildConfigField("String", "CHIRP_TELEGRAM_REDIRECT_URI", "\"$telegramRedirectUri\"")
        manifestPlaceholders["facebookAppId"] = facebookAppId
        manifestPlaceholders["facebookClientToken"] = facebookClientToken
        applicationId = "com.codephrex.chirp"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.credentials:credentials:1.6.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.facebook.android:facebook-login:19.0.0")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
