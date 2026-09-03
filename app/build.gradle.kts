plugins {

    alias(libs.plugins.android.application)

    alias(libs.plugins.kotlin.android)

    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.ksp)

    alias(libs.plugins.hilt)

}


android {

    namespace = "ba.evidencija.app"

    compileSdk = 36


    defaultConfig {

        applicationId = "ba.evidencija.app"

        minSdk = 26

        targetSdk = 36

        versionCode = 1

        versionName = "1.0"


        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

    }


    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )

        }
    packaging {

        resources {

                excludes += setOf(
                    "META-INF/DEPENDENCIES",
                    "META-INF/LICENSE",
                    "META-INF/LICENSE.txt",
                    "META-INF/NOTICE",
                    "META-INF/NOTICE.txt",
                    "META-INF/INDEX.LIST"
                )
            }
        }

    }


    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17

    }


    kotlinOptions {

        jvmTarget = "17"

    }


    buildFeatures {

        compose = true

    }

}



dependencies {
    implementation("androidx.documentfile:documentfile:1.0.1")

    implementation("org.apache.poi:poi-ooxml:5.5.1")

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.core.ktx)


    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )


    implementation(
        libs.androidx.activity.compose
    )


    implementation(
        platform(
            libs.androidx.compose.bom
        )
    )


    implementation(
        libs.androidx.compose.ui
    )


    implementation(
        libs.androidx.compose.ui.graphics
    )


    implementation(
        libs.androidx.compose.ui.tooling.preview
    )


    implementation(
        libs.androidx.compose.material3
    )


    implementation(
        libs.androidx.navigation.compose
    )

    implementation(
        libs.androidx.compose.material.icons
    )

    implementation(
        libs.androidx.room.runtime
    )


    implementation(
        libs.androidx.room.ktx
    )

    implementation(
        libs.androidx.lifecycle.viewmodel.compose
    )


    ksp(
        libs.androidx.room.compiler
    )

    implementation(
        libs.hilt.android
    )


    ksp(
        libs.hilt.compiler
    )


    implementation(
        libs.androidx.hilt.navigation.compose
    )


    testImplementation(
        libs.junit
    )


    androidTestImplementation(
        libs.androidx.test.ext.junit
    )


    androidTestImplementation(
        libs.espresso.core
    )


    debugImplementation(
        libs.androidx.compose.ui.tooling
    )

}