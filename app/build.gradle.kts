import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.serialization)
    alias(libs.plugins.kover)
    alias(libs.plugins.spotless)
}

/** Comes from local.properties or the environment, never from the code. Without it, the app opens as a demo. */
val mapsApiKey: String =
    providers
        .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText
        .map { text -> Properties().apply { load(text.reader()) }.getProperty("MAPS_API_KEY", "") }
        .orElse("")
        .get()
        .ifBlank { providers.environmentVariable("MAPS_API_KEY").getOrElse("") }

android {
    namespace = "io.github.guifami.iabmob"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        applicationId = "io.github.guifami.iabmob"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "2.0"
        buildConfigField("String", "MAPS_API_KEY", "\"$mapsApiKey\"")
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
    }

    buildTypes {
        release {
            // Enough to install on your own phone. A store needs its own key.
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        warningsAsErrors = true
        // New versions come out every week and should not break the build.
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.systemProperty("robolectric.pixelCopyRenderMode", "hardware") }
        }
    }
}

// "./gradlew spotlessApply" fixes the format.
spotless {
    kotlin {
        target("src/**/*.kt")
        ktlint()
    }
    kotlinGradle { ktlint() }
}

// The build fails below 100%. What draws and what only passes a call to Android is not counted.
kover {
    reports {
        filters {
            excludes {
                // Full of code that the compiler writes.
                annotatedBy("kotlinx.serialization.Serializable")
                classes(
                    "*.BuildConfig",
                    "*.IabMob*",
                    "*.MainActivity*",
                    "*.ui.*",
                    "*.device.*",
                )
            }
        }
        verify {
            rule {
                minBound(100, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.LINE)
                minBound(100, kotlinx.kover.gradle.plugin.dsl.CoverageUnit.BRANCH)
            }
        }
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.coroutines.play.services)
    implementation(libs.datastore)
    implementation(libs.lifecycle.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.maps.compose)
    implementation(libs.okhttp)
    implementation(libs.okhttp.coroutines)
    implementation(libs.play.services.location)
    implementation(libs.serialization.json)

    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.test.junit4)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.robolectric)
    debugImplementation(libs.compose.test.manifest)
}
