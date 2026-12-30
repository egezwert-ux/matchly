# Matchly Predictions - Manuel Kurulum Adımları (Manual Setup Steps)

Bu dosya, projenizi çalıştırmak için yapmanız gereken manuel işlemleri adım adım anlatır. Kodların çoğu hazırdır, ancak Android Studio projesini oluşturup dosyaları içine atmanız gerekmektedir.

## 1. Backend (Sunucu) Kurulumu
Backend kodları `backend/` klasöründe hazırdır.

1.  **Terminal Açın**: `backend` klasörüne gidin.
    ```bash
    cd backend
    ```
2.  **Bağımlılıkları Yükleyin**:
    ```bash
    npm install
    # (Eğer hata alırsanız Node.js yüklü olduğundan emin olun)
    ```
3.  **Sunucuyu Başlatın**:
    ```bash
    npm start
    ```
    *   Sunucu şu adreste çalışacak: `http://localhost:3000/api/predictions`
    *   **NOT**: Gerçek verileri çekmek için `server.js` dosyasındaki API Key kısmını kendi Metryx Key'inizle değiştirin.

## 2. Android Uygulama Kurulumu (Android Studio)
Android kodları `android/` klasöründe hazırdır ancak bunları çalışan bir projeye taşımanız gerekiyor.

1.  **Android Studio'yu Açın**:
    *   New Project -> **Empty Activity (Compact)** seçin.
    *   Name: `Matchly Predictions`
    *   Package Name: `com.matchly.predictions` (**ÖNEMLİ**: Kodlardaki package ismiyle aynı olmalı)
    *   Language: **Kotlin**
    *   Build Configuration: **Kotlin DSL** (önerilen)

2.  **Bağımlılıkları Ekleyin (`build.gradle.kts` - Module: app)**:
    `dependencies { ... }` bloğuna şunları ekleyin ve "Sync Now" yapın:
    ```kotlin
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    
    // JSON Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // Networking (Retrofit)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    
    // Google Ads (AdMob)
    implementation("com.google.android.gms:play-services-ads:23.0.0")
    ```

3.  **Dosyaları Kopyalayın**:
    Benim oluşturduğum `android/app/src/main/java/com/matchly/predictions/` içindeki tüm klasörleri (`ui`, `data`, `viewmodel`, `ads`) Android Studio'daki projenizin aynı yoluna (`com.matchly.predictions` paketinin altına) sürükleyip bırakın.

4.  **İzinleri Ekleyin (`AndroidManifest.xml`)**:
    `<application>` etiketinin **üstüne** şu izni ekleyin:
    ```xml
    <uses-permission android:name="android.permission.INTERNET" />
    ```
    `<application>` etiketinin **içine** şu AdMob kodunu ekleyin:
    ```xml
    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="ca-app-pub-3940256099942544~3347511713"/>
    ```

5.  **MainActivity'yi Güncelleyin**:
    Android Studio'daki `MainActivity.kt` dosyasının içeriğini, oluşturduğum `IMPLEMENTATION_PLAN.md` dosyasındaki örnek kod ile değiştirin.

6.  **Uygulamayı Çalıştırın**:
    Emulator veya telefonunuzda çalıştırın.

## 3. Önemli Notlar
*   **API Key**: `server.js` dosyası şu an "Mock Data" (sahte veri) döndürüyor. Gerçek Metryx verileri için API Key'inizi `server.js` içine girip ilgili satırları açmanız (uncomment) gerekir.
*   **IP Adresi**: Android Emulator kullanıyorsanız `10.0.2.2`, gerçek cihaz kullanıyorsanız bilgisayarınızın yerel IP adresini (örn: 192.168.1.X) kullanın. `server.js` ve Android kodlarındaki URL'leri buna göre ayarlayın.
