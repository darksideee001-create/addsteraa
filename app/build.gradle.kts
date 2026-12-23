plugins {
    id("com.android.application")
}

val ksPath = rootProject.file("keystore.properties")
val ksProps = if (ksPath.exists()) {
    java.util.Properties().apply { ksPath.inputStream().use { load(it) } }
} else {
    null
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

    if (ksProps != null) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(ksProps.getProperty("storeFile"))
                storePassword = ksProps.getProperty("storePassword")
                keyAlias = ksProps.getProperty("keyAlias")
                keyPassword = ksProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (ksProps != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
