plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

val versionMajor = 2
val versionMinor = 0
val versionPatch = 0
val sdkVersionName = "$versionMajor.$versionMinor.$versionPatch"

android {
    namespace = "com.vivarepublica.loginsdk"
    compileSdk = 35

    defaultConfig {
        minSdk = 23
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        targetSdk = 35
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            buildConfigField("String", "VERSION_NAME", "\"$sdkVersionName\"")
        }
        release {
            buildConfigField("String", "VERSION_NAME", "\"$sdkVersionName\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.vivarepublica"
                artifactId = project.name
                version = sdkVersionName
            }
        }
    }
}

tasks.register<Copy>("exportLib") {
    from("build/outputs/aar/")
    into("release/")
    include("${project.name}-release.aar")
    rename("${project.name}-release.aar", "${project.name}-$sdkVersionName.aar")
    dependsOn("assembleRelease")
}
