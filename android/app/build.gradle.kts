import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// Schematy Room trafiają do repozytorium — z nich powstają przyszłe migracje.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "com.kropi.hydration"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.kropi.hydration"
        minSdk = 26
        targetSdk = 36
        versionCode = 21
        versionName = "1.19.0" // x-release-please-version
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Wydania z GitHuba (flavor „github"): Szpila czyta dane Kropi przez uprawnienie na poziomie
    // podpisu, więc Kropi MUSI być podpisane tym samym kluczem co Szpila. Klucz podaje
    // android/keystore.properties (poza gitem: storeFile, storePassword, keyAlias, keyPassword).
    // Bez niego build wraca do klucza debug — instaluje się, ale Szpila nie dostanie wtedy żadnych danych.
    fun loadProps(name: String) = Properties().apply {
        val f = rootProject.file(name)
        if (f.exists()) f.inputStream().use { load(it) }
    }
    fun signingFrom(configName: String, props: Properties) =
        if (props.isEmpty) null else signingConfigs.create(configName) {
            storeFile = rootProject.file(props.getProperty("storeFile"))
            storePassword = props.getProperty("storePassword")
            keyAlias = props.getProperty("keyAlias")
            keyPassword = props.getProperty("keyPassword")
        }

    val sharedSigning = signingFrom("shared", loadProps("keystore.properties"))
    // Wydania w Google Play (flavor „play"): to klucz UPLOADU (Play podpisuje potem własnym kluczem
    // aplikacji). Plik android/upload.properties ma te same cztery pola co keystore.properties.
    val uploadSigning = signingFrom("upload", loadProps("upload.properties"))

    // Dwa warianty tej samej aplikacji (ten sam applicationId, ale inne podpisy — nie da się
    // przechodzić między nimi bez odinstalowania):
    //  - github: APK z wydań GitHuba, samoaktualizacja z GitHuba i integracja ze Szpilą;
    //  - play:   bundle dla Google Play, bez INTERNET, instalatora APK i integracji ze Szpilą.
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            buildConfigField("boolean", "UPDATER_ENABLED", "true")
            buildConfigField("boolean", "CLEAN_CONTENT", "false")
            signingConfig = sharedSigning ?: signingConfigs.getByName("debug")
        }
        create("play") {
            dimension = "distribution"
            buildConfigField("boolean", "UPDATER_ENABLED", "false")
            // Bez przekleństw w trybie „ostro" (wymóg przejrzystości oceny wiekowej w Google Play).
            buildConfigField("boolean", "CLEAN_CONTENT", "true")
            signingConfig = uploadSigning ?: signingConfigs.getByName("debug")
        }
    }

    buildTypes {
        debug {
            sharedSigning?.let { signingConfig = it }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Podpis wybiera flavor (github → shared, play → upload).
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
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        getByName("main") {
            kotlin.srcDirs("src/main/kotlin")
        }
        getByName("github") {
            kotlin.srcDirs("src/github/kotlin")
        }
        getByName("play") {
            kotlin.srcDirs("src/play/kotlin")
        }
        getByName("test") {
            kotlin.srcDirs("src/test/kotlin")
        }
    }
}

dependencies {
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.2")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.glance:glance-appwidget:1.1.0")
    implementation("androidx.glance:glance-material3:1.1.0")

    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.health.connect:connect-client:1.1.0")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:rules:1.6.1")
    androidTestImplementation("androidx.work:work-testing:2.9.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    testImplementation("junit:junit:4.13.2")
    // Na JVM org.json z Androida to atrapa — testy formatu kopii i parsera wydań potrzebują prawdziwego.
    testImplementation("org.json:json:20240303")

    // Testy interfejsu Compose na JVM (Robolectric): szybkie i bez emulatora, więc działają w CI.
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.work:work-testing:2.9.1")
    testImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
