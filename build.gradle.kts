// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
    dependencies {
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.47")
        classpath("androidx.navigation:navigation-safe-args-gradle-plugin:2.7.4")
    }
}

plugins {
    alias(libs.plugins.android.application) version "8.6.1" apply false
    alias(libs.plugins.kotlin.android) version "1.9.24" apply false
    id("com.google.dagger.hilt.android") version "2.47" apply false
    id("androidx.navigation.safeargs.kotlin") version "2.7.4" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}