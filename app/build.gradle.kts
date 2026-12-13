plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.axelsarassamit.ridedeck.dash"
    compileSdk = 36
    buildFeatures { buildConfig = true }
    defaultConfig {
        applicationId = "com.axelsarassamit.ridedeck.dash"
        minSdk = 26
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val releaseVersion = (System.getenv("DASH_VERSION_NAME") ?: "0.13.7").removePrefix("v")
        require(Regex("[0-9]{1,3}\\.[0-9]{1,2}\\.[0-9]{1,2}").matches(releaseVersion)) { "Use numeric major.minor.patch; minor and patch must be under 100" }
        val parts = releaseVersion.split(".").map(String::toInt)
        // Epoch 100000 preserves updates from mistakenly distributed 1.x development APKs.
        // Future production 1.0.0 = 110000, above every 0.x development version.
        val encodedCode = 100000 + parts[0] * 10000 + parts[1] * 100 + parts[2]
        val explicitCode = System.getenv("DASH_VERSION_CODE")
        require(explicitCode == null || explicitCode.toIntOrNull() == encodedCode) {
            "DASH_VERSION_CODE must equal the deterministic epoch version code $encodedCode so updater validation agrees"
        }
        require(encodedCode > 10308) { "Never downgrade the existing Dash update path" }
        versionCode = encodedCode
        versionName = releaseVersion
    }
    signingConfigs {
        create("release") {
            val path = System.getenv("DASH_KEYSTORE_PATH")
            if (!path.isNullOrBlank()) {
                storeFile = file(path)
                storePassword = System.getenv("DASH_KEYSTORE_PASSWORD")
                keyAlias = "ridedeck-dash"
                keyPassword = System.getenv("DASH_KEYSTORE_PASSWORD")
            }
        }
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug"; versionNameSuffix = "-dev" }
        release { signingConfig = signingConfigs.getByName("release") }
    }
    testBuildType = providers.gradleProperty("phoneTestVariant").orElse("debug").get()
    testOptions { unitTests.isIncludeAndroidResources = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("org.opencv:opencv:4.12.0")
    implementation("androidx.core:core:1.16.0")
    implementation("androidx.media3:media3-transformer:1.11.1")
    implementation("androidx.media3:media3-effect:1.11.1")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
}
