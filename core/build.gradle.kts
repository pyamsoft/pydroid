/*
 * Copyright 2026 pyamsoft
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at:
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
  alias(libs.plugins.android) apply true

  `maven-publish` apply true
}

android {
  namespace = "com.pyamsoft.pydroid.core"

  compileSdk = libs.versions.compileSdk.get().toInt()
  compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()

  defaultConfig {
    minSdk = libs.versions.minSdk.get().toInt()

    // Consumer proguard file
    consumerProguardFiles("consumer-rules.pro")

    // Android Testing
    // https://developer.android.com/training/testing/instrumented-tests
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21

    // Flag to enable support for the new language APIs
    isCoreLibraryDesugaringEnabled = true
  }

  publishing {
    singleVariant("release") {
      withSourcesJar()
      withJavadocJar()
    }
  }

  buildTypes {
    debug {
      isMinifyEnabled = false
      isShrinkResources = false
    }

    release {
      isMinifyEnabled = false
      isShrinkResources = false
    }
  }

  buildFeatures {
    buildConfig = false
  }

  testOptions { unitTests { isIncludeAndroidResources = true } }
}

kotlin {
  compilerOptions {
    languageVersion = KotlinVersion.KOTLIN_2_5
    jvmTarget = JvmTarget.JVM_21
    freeCompilerArgs.add("-Xexplicit-api=strict")
  }
}

publishing {
  publications {
    register<MavenPublication>("PYDroid") { afterEvaluate { from(components["release"]) } }
  }
}

dependencies {
  coreLibraryDesugaring(libs.android.desugar)

  // Expose annotations
  api(libs.androidx.annotation)

  // Expose Coroutines
  api(libs.kotlinx.coroutines)

  // Testing
  testImplementation(libs.kotlin.test)
  testImplementation(libs.kotlinx.coroutines.android)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.junit)
  testImplementation(libs.robolectric)

  androidTestImplementation(libs.androidx.testRunner)
  androidTestImplementation(libs.kotlin.test)
  androidTestImplementation(libs.kotlinx.coroutines.test)
  androidTestImplementation(libs.kotlinx.coroutines.android)
}
