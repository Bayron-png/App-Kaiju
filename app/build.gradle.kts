plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    jacoco
}

android {
    namespace = "cl.kaiju.appkaiju"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.kaiju.appkaiju"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../APK-Firma/kaiju_key") // Ruta del keystore
            storePassword = "kaiju123"                        // Contraseña de la keystore
            keyAlias = "kaiju"                                // Alias de la llave
            keyPassword = "kaiju123"                          // Contraseña de la llave
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    // Code Scanner de Google Play Services
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    // Retrofit + Gson (para consumir la PokéAPI)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Coil (para cargar las imágenes de los Pokémon por URL en Compose)
    implementation("io.coil-kt:coil-compose:2.7.0")

    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.material:material-icons-extended")
    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation(kotlin("test"))
    testImplementation("io.mockk:mockk:1.13.13")
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val excludes = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",
        "**/ui/**",
        "**/theme/**",
        "**/*_Impl*.*",
        "**/data/dao/**",
        "**/navigation/**",
        "**/di/**",
        "**/MainActivity*.*",
        "**/*ComposableSingletons*.*",
        "**/util/NotificacionStock*.*",
        "**/util/RememberEasterEggDetectorKt*.*",
        "**/util/EscanerCodigoBarrasKt*.*"
    )

    val buildDirPath = layout.buildDirectory.get().asFile

    val classDirs = listOf(
        "tmp/kotlin-classes/debug",
        "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes",
        "intermediates/javac/debug/compileDebugJavaWithJavac/classes"
    )

    classDirectories.setFrom(
        files(classDirs.map { fileTree("$buildDirPath/$it") { exclude(excludes) } })
    )

    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include("**/*.exec")
        }
    )
}