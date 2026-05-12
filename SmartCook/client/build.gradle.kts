plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
}

group = "hsflensburg.smartcook"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvm()                       // Android & Desktop
    js(IR) {                    // Browser-JS
        browser { binaries.library() }
    }


    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(projects.common)
                implementation("io.ktor:ktor-client-core:2.3.0")
                implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
                implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
            }
        }
        val jvmMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-cio:2.3.0")
            }
        }
        val jsMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-js:2.3.0")
            }
        }
//        val iosMain by creating {
//            dependencies {
//                implementation("io.ktor:ktor-client-ios:2.3.0")
//            }
//        }

    }
}

