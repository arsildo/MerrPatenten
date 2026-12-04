@file:OptIn(
    org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class,
)

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "merrPatenten.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(projects.sharedUi)
            implementation(projects.sharedCore.designSystem)

            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.components.resources)

            npm("@sqlite.org/sqlite-wasm", "3.49.1-build2")
        }
    }
}

// Fill index.html's preload list with the hashed .wasm names webpack emitted, so the browser fetches
// them in parallel instead of one after another.
tasks.named<Sync>("wasmJsBrowserDistribution") {
    val webpackOutput = layout.buildDirectory.dir("kotlin-webpack/wasmJs/productionExecutable").get().asFile
    filesMatching("index.html") {
        filter { line ->
            val marker = "/*@WASM_PRELOADS@*/"
            if (!line.contains(marker)) return@filter line
            // Only webpack's content-hashed modules; sqlite3.wasm is fetched by the worker, not the page.
            val wasmFiles = webpackOutput.listFiles { file -> file.name.matches(Regex("[0-9a-f]{20}\\.wasm")) }.orEmpty()
            check(wasmFiles.isNotEmpty()) {
                "No hashed .wasm files found in $webpackOutput"
            }
            line.replace(marker, wasmFiles.map { "\"${it.name}\"" }.sorted().joinToString(", "))
        }
    }
}
