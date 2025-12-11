plugins {
    id("com.android.application")
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.fitlife"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.fitlife"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_KEY", "\"VbsQ6DCUWNKsGEpI3t50Gg==KbBt7mtefdNjneFq\"")
            buildConfigField("String", "BASE_URL", "\"https://api.api-ninjas.com/v1/exercises\"")
        }

        release {
            buildConfigField("String", "API_KEY", "\"VbsQ6DCUWNKsGEpI3t50Gg==KbBt7mtefdNjneFq\"")
            buildConfigField("String", "BASE_URL", "\"https://api.api-ninjas.com/v1/exercises\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // AndroidX Core & UI
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.fragment:fragment-ktx:1.8.2")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Lottie Animations
    implementation("com.airbnb.android:lottie:6.3.0")

    // Volley for HTTP Requests
    implementation("com.android.volley:volley:1.2.1")

    // Glide for Image Loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation("de.hdodenhof:circleimageview:3.1.0")

    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")


    // Firebase BOM + Modules
    implementation(platform("com.google.firebase:firebase-bom:33.3.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-firestore")

    // Clans Floating Action Button
    implementation("com.github.clans:fab:1.6.4")

    // Retrofit for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp (for logging/interceptors)
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

   // implementation("com.google.android.gms:play-services-auth:22.3.0")
    implementation("com.facebook.android:facebook-login:16.3.0")
    implementation("com.google.firebase:firebase-appcheck-playintegrity")


    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
