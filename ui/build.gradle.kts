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
  alias(libs.plugins.compose.compiler) apply true

  `maven-publish` apply true
}

android {
  namespace = "com.pyamsoft.pydroid.ui"

  compileSdk = libs.versions.compileSdk.get().toInt()
  compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()

  defaultConfig {
    minSdk = libs.versions.minSdk.get().toInt()

    // Consumer proguard file
    consumerProguardFiles("consumer-rules.pro")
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
    compose = true
  }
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

  // DataStore
  implementation(libs.androidx.dataStore)

  // Lifecycle support
  implementation(libs.androidx.lifecycle)
  implementation(libs.androidx.lifecycle.compose)

  // Needed just for androidx.preference.PreferenceManager
  // Eventually, big G may push for DataStore being a requirement, which will be pain
  // This pulls in all the UI bits too, which is a little lame.
  implementation(libs.androidx.preference)

  // Compose
  implementation(libs.compose.ui)
  implementation(libs.compose.animation)
  implementation(libs.compose.material3)

  // Compose Preview
  compileOnly(libs.compose.ui.tooling.preview)
  debugImplementation(libs.compose.ui.tooling)

  // For LocalActivity in compose
  implementation(libs.androidx.activity.compose)

  // Compose Image loading
  implementation(libs.coil.compose)

  implementation(libs.androidx.core)

  api(project(":arch"))
  api(project(":billing"))
  api(project(":bootstrap"))
  api(project(":util"))
  api(project(":theme"))
}
