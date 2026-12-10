@file:OptIn(
    org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class,
    org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl::class,
)

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

compose.resources {
    publicResClass = true
}

kotlin {
    android {
        namespace = "com.arsildo.merrpatenten.shared.core.designsystem"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 31
        androidResources.enable = true
        withHostTest {}
    }

    iosArm64()
    iosSimulatorArm64()
    export {
        swift {
            moduleName = "DesignSystem"
            rootPackage = "com.arsildo.merrpatenten.shared.core.designsystem"
            xcodeIntegration()
        }
    }
    jvm()
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.material3)
            api(libs.compose.material3.adaptive)
            api(libs.compose.material3.adaptive.layout)

            implementation(libs.androidx.annotation)
            implementation(libs.androidx.graphics.shapes)
            api(libs.kotlinx.datetime)

            implementation(project.dependencies.platform(libs.coil.bom))
            implementation(libs.coil.compose)

            implementation(libs.haze)
            implementation(libs.haze.blur)
        }
        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
