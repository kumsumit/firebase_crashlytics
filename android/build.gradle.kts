import org.gradle.api.JavaVersion
import org.gradle.api.Project

group = "io.flutter.plugins.firebase.crashlytics"
version = "1.0-SNAPSHOT"

plugins {
    id("com.android.library")
}

apply(from = "local-config.gradle.kts")

rootProject.allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val firebaseCoreProject =
    findProject(":firebase_core")
        ?: throw GradleException(
            "Could not find the firebase_core FlutterFire plugin, " +
                "have you added it as a dependency in your pubspec?"
        )

if (!firebaseCoreProject.properties.containsKey("FirebaseSDKVersion")) {
    throw GradleException(
        "A newer version of the firebase_core FlutterFire plugin is required, " +
            "please update your firebase_core pubspec dependency."
    )
}

fun getRootProjectExtOrCoreProperty(
    name: String,
    firebaseCoreProject: Project,
): Any {
    val flutterFire =
        rootProject.extensions.extraProperties
            .properties["FlutterFire"] as? Map<*, *>

    return flutterFire?.get(name)
        ?: firebaseCoreProject.properties[name]
        ?: throw GradleException("Property '$name' not found")
}

val compileSdkValue = extra["compileSdk"] as Int
val minSdkValue = extra["minSdk"] as Int
val targetSdkValue = extra["targetSdk"] as Int
val javaVersion = extra["javaVersion"] as JavaVersion

android {
    namespace = "io.flutter.plugins.firebase.crashlytics"

    compileSdk = compileSdkValue

    defaultConfig {
        minSdk = minSdkValue

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        disable += "InvalidPackage"
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(
        platform(
            "com.google.firebase:firebase-bom:${
                getRootProjectExtOrCoreProperty(
                    "FirebaseSDKVersion",
                    firebaseCoreProject,
                )
            }"
        )
    )

    implementation("com.google.firebase:firebase-crashlytics")

    implementation("androidx.annotation:annotation:1.10.0")

    testImplementation("junit:junit:4.13.2")
}

apply(from = "user-agent.gradle.kts")