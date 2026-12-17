import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlinx.kover")
}

// Firma del APK de release con la llave keystore/rinconsur.jks.
// Las contraseñas se leen de keystore.properties (en .gitignore, no se sube a GitHub).
val keystorePropsFile: File = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}

android {
    namespace = "cl.duocuc.rinconsuranalytics"
    compileSdk = 35

    defaultConfig {
        applicationId = "cl.duocuc.rinconsuranalytics"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URLs de los microservicios, se leen desde gradle.properties
        val accesosUrl = (project.findProperty("RINCONSUR_ACCESOS_URL") as String?) ?: "http://10.0.2.2:8080/"
        val usuariosUrl = (project.findProperty("RINCONSUR_USUARIOS_URL") as String?) ?: "http://10.0.2.2:8081/"
        buildConfigField("String", "ACCESOS_URL", "\"$accesosUrl\"")
        buildConfigField("String", "USUARIOS_URL", "\"$usuariosUrl\"")
    }

    signingConfigs {
        create("release") {
            if (keystorePropsFile.exists()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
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
    buildFeatures {
        compose = true
        buildConfig = true // necesario para las URLs de BuildConfig
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Navegación Compose
    implementation("androidx.navigation:navigation-compose:2.8.3")

    // Material Icons Extended
    implementation("androidx.compose.material:material-icons-extended")

    // ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")

    // Retrofit: cliente HTTP que convierte la API REST en una interfaz Kotlin
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    // Convertidor JSON <-> objetos Kotlin usando Gson
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // OkHttp: motor HTTP de Retrofit + interceptor para ver las peticiones en Logcat
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Corrutinas (las funciones suspend de Retrofit se llaman desde viewModelScope)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Room: muestras pendientes de envío y fotos de evidencia
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Biometric Authentication
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    // CameraX
    val cameraxVersion = "1.4.1"
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")

    // Testing (pruebas unitarias en la JVM, carpeta src/test)
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1") // runTest + Dispatchers.setMain
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")          // servidor HTTP falso para probar Retrofit
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Cobertura de la lógica (ViewModel, Repository, model y util). Se excluye lo que necesita un
// dispositivo: pantallas Compose, navegación, Room/DataStore y el armado de dependencias.
kover {
    reports {
        filters {
            excludes {
                packages(
                    "cl.duocuc.rinconsuranalytics.view",
                    "cl.duocuc.rinconsuranalytics.view.components",
                    "cl.duocuc.rinconsuranalytics.navigations",
                    "cl.duocuc.rinconsuranalytics.theme",
                    "cl.duocuc.rinconsuranalytics.di",
                    "cl.duocuc.rinconsuranalytics.data.local",
                    "cl.duocuc.rinconsuranalytics.data.datastore",
                    "cl.duocuc.rinconsuranalytics.data.remote"
                )
                classes("*.BuildConfig", "*.MainActivity*", "*.ComposableSingletons*")
            }
        }
        verify {
            rule("Minimo 80% de la logica") { minBound(80) }
        }
    }
}
