plugins {
    id("com.android.application")
}

val ksFile = rootProject.file("keystore.properties")
val ks: Map<String, String> = if (ksFile.exists()) {
    ksFile.readLines()
        .mapNotNull { line ->
            val idx = line.indexOf('=')
            if (idx <= 0 || line.startsWith("#")) null
            else line.substring(0, idx).trim() to line.substring(idx + 1).trim()
        }
        .toMap()
} else {
    emptyMap()
}

android {
    namespace = "com.smartapp.reader"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.smartapp.reader"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    if (ks.isNotEmpty()) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(ks.getValue("storeFile"))
                storePassword = ks.getValue("storePassword")
                keyAlias = ks.getValue("keyAlias")
                keyPassword = ks.getValue("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (ks.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
