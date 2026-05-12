import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    kotlin("plugin.serialization") version "2.0.21"

}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.ui)
                implementation(compose.material)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                implementation(compose.materialIconsExtended)

                implementation(libs.androidx.navigation.compose)
                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.androidx.lifecycle.runtime.compose)

                implementation("io.ktor:ktor-client-core:2.3.0")
                implementation("io.ktor:ktor-client-cio:2.3.4")
                implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
                implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")

                implementation(projects.common)
                implementation(projects.client)

                implementation(compose.runtime)

            }
        }

        val androidMain by getting {
            dependencies {
                implementation(compose.preview)
                implementation(compose.ui)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.ui.tooling.preview.android)
                implementation(libs.androidx.activity.ktx)
                implementation("io.ktor:ktor-client-cio:2.3.4")
                implementation("com.auth0:java-jwt:4.4.0")
                implementation("io.coil-kt.coil3:coil-compose:3.3.0")
                implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
                implementation("com.google.accompanist:accompanist-permissions:0.36.0")
                implementation("com.google.accompanist:accompanist-systemuicontroller:0.36.0")

                implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
                implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")
                implementation("androidx.compose.ui:ui-graphics-android:1.8.2")

            }
        }

        val desktopMain by getting {
            dependencies {
                implementation(compose.ui)
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
                implementation("io.ktor:ktor-client-cio:2.3.4")
                implementation("com.auth0:java-jwt:4.4.0")

            }
        }
    }
//    sourceSets {
//        val desktopMain by getting
//
//        androidMain.dependencies {
//            implementation(compose.preview)
//            implementation(libs.androidx.activity.compose)
//            implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
//            implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
//            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")
//            implementation("androidx.compose.ui:ui-graphics-android:1.8.2")
//            implementation(compose.ui)
//            implementation("io.ktor:ktor-client-cio:2.3.4")
//            implementation("com.auth0:java-jwt:4.4.0")
//            implementation("io.coil-kt.coil3:coil-compose:3.3.0")
//            implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
//            implementation("com.google.accompanist:accompanist-permissions:0.36.0")
//        }
//        commonMain.dependencies {
//            implementation(compose.runtime)
//            implementation(compose.foundation)
//            implementation(compose.material)
//            implementation(compose.ui)
//            implementation(compose.components.resources)
//            implementation(compose.components.uiToolingPreview)
//            implementation(libs.androidx.lifecycle.viewmodel)
//            implementation(libs.androidx.lifecycle.runtime.compose)
//            implementation("io.ktor:ktor-client-core:2.3.0")
//            implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
//            implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
//            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")
//            implementation(projects.common)
//            implementation(projects.client)
//            implementation("io.ktor:ktor-client-cio:2.3.4")
//            implementation(libs.androidx.navigation.compose)
//            implementation(compose.ui)
//        }
//        desktopMain.dependencies {
//            implementation(compose.desktop.currentOs)
//            implementation(libs.kotlinx.coroutines.swing)
//            implementation("io.ktor:ktor-client-cio:2.3.4")
//            implementation("com.auth0:java-jwt:4.4.0")
//            implementation(compose.ui)
//        }
//    }
}

android {
    namespace = "hsflensburg.smartcook"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "hsflensburg.smartcook"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
//dependencies {
//    implementation("androidx.compose.ui:ui-text-android:1.8.2")
//    implementation(libs.androidx.foundation.android)
//    implementation(libs.androidx.material)
//    implementation(libs.androidx.foundation.layout.android)
//    implementation(libs.androidx.material3.android)
//    implementation(libs.androidx.ui.android)
//    implementation(libs.androidx.foundation.layout.android)
//    implementation(libs.androidx.foundation.layout.android)
//    implementation(libs.androidx.foundation.layout.android)
//    implementation(libs.androidx.foundation.layout.android)
//    implementation(libs.androidx.ui.android)
//    implementation(libs.androidx.ui.android)
//    implementation(libs.androidx.ui.android)
//    implementation(libs.androidx.runtime.android)
//    implementation(libs.androidx.compose.material)
//    implementation(libs.androidx.ui.tooling.preview.android)
//    implementation(libs.androidx.activity.ktx)
//}


compose.desktop {
    application {
        mainClass = "hsflensburg.smartcook.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "hsflensburg.smartcook"
            packageVersion = "1.0.0"
        }
    }
}
