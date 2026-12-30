# Android Studio Configuration Sorunlarını Çözme Rehberi

Android Studio'da "Configuration" veya "Gradle Sync" hataları alıyorsanız, muhtemelen versiyon uyumsuzlukları veya eksik ayarlardan kaynaklanıyordur. İşte en yaygın çözümler:

## 1. Package Name (Paket İsmi) Kontrolü
En sık yapılan hata, proje oluştururken farklı bir paket ismi kullanmaktır. Kodlarımız `com.matchly.predictions` paketine göre yazılmıştır.

*   **Dosya**: `app/build.gradle.kts`
*   **Kontrol**: `android { ... }` bloğu içindeki `namespace` değeri.
    ```kotlin
    android {
        namespace = "com.matchly.predictions" // BURASI KESİNLİKLE BU ŞEKİLDE OLMALI
        compileSdk = 34 // veya 33, 35
        ...
    }
    ```
*   Eğer burası farklıysa (örneğin `com.example.matchlypredictions`), benim verdiğim kodlardaki `package com.matchly.predictions...` satırları hata verir.
*   **Çözüm**: `namespace` değerini `com.matchly.predictions` yapın ve "Sync Now" butonuna basın.

## 2. JDK (Java) Versiyonu
Gradle'ın çalışması için doğru Java versiyonu seçili olmalı.

*   **Menü**: File > Settings > Build, Execution, Deployment > Build Tools > Gradle
*   **Ayar**: "Gradle JDK" kısmını **jbr-17** veya **1.8** değil, **Android Studio default JDK** (genelde 17 veya 21) olarak seçin.

## 3. build.gradle.kts (Module: app) Tam Örneği
Eğer bağımlılıkları eklerken hata aldıysanız, `app` klasöründeki `build.gradle.kts` dosyasının içeriğini tamamen silip aşağıdaki çalışan standart yapılandırmayı yapıştırın:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
}

android {
    namespace = "com.matchly.predictions"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.matchly.predictions"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    
    // --- BİZİM EKLEDİKLERİMİZ ---
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    implementation("com.google.android.gms:play-services-ads:23.0.0")
    // ---------------------------

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
```

**Not**: Eğer `libs.plugins...` kısımlarında hata verirse (kırmızı olursa), projeniz eski stil `plugins { id("com.android.application") ... }` kullanıyor olabilir. Android Studio sürümünüze göre bu değişir. En temiz çözüm:
1. Dependencies bloğundaki **"BİZİM EKLEDİKLERİMİZ"** kısmını kendi dosyanıza ekleyin.
2. `namespace`'in doğru olduğundan emin olun.
3. Sağ üstteki fil simgesine (**Sync Project with Gradle Files**) basın.

## 4. Dosya Yolu Hataları
Dosyaları (Code) yanlış klasöre atmış olabilirsiniz.
*   Dosyalar şu yolda mı?
    `src/main/java/com/matchly/predictions/ui/MainScreen.kt`
*   Şu yolda OLMAMALI:
    `src/main/java/com/example/matchlypredictions/ui/MainScreen.kt`
*   Eğer klasör yapınız `com/matchly/predictions` değilse, kod dosyalarının en üstündeki `package com.matchly.predictions...` satırı hata verir.
    *   **Çözüm**: Ya klasör yapısını düzeltin ya da kod dosyasındaki package satırını projenize göre değiştirin. (Klasörü düzeltmek daha kolaydır).

## 5. Clean & Rebuild
Bazen Android Studio önbelleği bozulur.
*   **Menu**: Build > **Clean Project**
*   Ardından: Build > **Rebuild Project**

Eğer hala hata alıyorsanız, hatanın ekran görüntüsündeki "Build Output" (Alt panel) kısmında yazan hatayı okumanız gerekir. Genelde "Could not find..." veya "Unresolved reference..." yazar.
