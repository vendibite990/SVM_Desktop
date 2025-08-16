plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.MD"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.SK"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
    }

    buildTypes {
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

    packaging {
        resources {
            excludes += "META-INF/INDEX.LIST"
            excludes += "META-INF/*.SF"
            excludes += "META-INF/*.DSA"
            excludes += "META-INF/*.RSA"
            excludes += "META-INF/io.netty.versions.properties"
        }
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.legacy.support)
    implementation(libs.multidex)
    implementation(libs.cardview)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.commons.io)
    implementation(libs.netty.all)
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)

    implementation(libs.filament.android)
    implementation(libs.gif.drawable)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.testng)

    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    implementation(libs.zxing.embedded)
    implementation(libs.zxing.core)

    implementation(libs.play.ads.identifier)
    implementation(libs.volley)
}
