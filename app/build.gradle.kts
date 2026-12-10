plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.pla.manajer"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pla.manajer"
        minSdk = 24
        targetSdk = 34
        // Repo C30: versionCode (1000 + nomor run) dan versionName
        // (1.4.<nomor run>, sejalan garis 1.4 repo utama dan selalu
        // di atas 1.3.2 lama) diisi workflow supaya setiap build
        // selalu lebih tinggi dari sebelumnya, tidak pernah ditolak
        // sebagai penurunan versi, dan tag GitHub Release untuk
        // PLA Store tidak bertabrakan antar-build.
        versionCode = System.getenv("PLA_VERSION_CODE")?.toIntOrNull() ?: 100
        versionName = System.getenv("PLA_VERSION_NAME") ?: "1.3.2"

    }

    // Repo KHUSUS 32-bit (Realme C30 / HP Cina Android Go).
    // Satu varian mesin (flavor g32) — latar belakang:
    // Pustaka FFmpeg utama (ffmpeg-kit-full-gpl, ffmpegkit-maintained)
    // HANYA menyediakan pustaka native 64-bit (arm64-v8a + x86_64) di
    // semua lini rilisnya — tidak ada armeabi-v7a, sehingga HP yang
    // Android-nya 32-bit (mis. Realme C30, Android 11 Go) menolak
    // pemasangan. Ronde sebelumnya varian 32-bit dikemas TANPA pustaka
    // native (bisa dipasang, tetapi editor audio/video tidak jalan).
    // Sekarang varian 32-bit diberi mesin FFmpeg 32-bit SUNGGUHAN:
    // - flavor g64: ffmpeg-kit 8.1.9 seperti sebelumnya (perilaku tidak
    //   berubah sama sekali), APK hanya berisi lib/arm64-v8a.
    // - flavor g32: MobileFFmpeg 4.4.LTS full-gpl (FFmpeg 4.4, menyediakan
    //   armeabi-v7a siap pakai) di balik kelas jembatan dengan paket &
    //   antarmuka yang sama seperti FFmpegKit (source-set g32), sehingga
    //   kode editor tidak ditulis dua kali. APK hanya berisi
    //   lib/armeabi-v7a.
    // Nama berkas keluaran disamakan dengan pola lama lewat
    // androidComponents di bawah: app-arm64-v8a-release.apk dan
    // app-armeabi-v7a-release.apk.
    flavorDimensions += "engine"
    productFlavors {
        create("g32") {
            dimension = "engine"
            ndk { abiFilters += "armeabi-v7a" }
        }
    }

    signingConfigs {
        getByName("debug") {
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
        // Kunci rilis TETAP yang sama dengan PLA Game (perintah Lutfi 2026-12-07):
        // dibaca dari environment yang diisi workflow dari secret repo
        // (PLA_KEYSTORE_BASE64 didekode menjadi PLA_KEYSTORE_FILE di CI).
        // Bila env tidak ada (build lokal), rilis jatuh ke kunci debug seperti dulu.
        create("plaRelease") {
            val keystorePath = System.getenv("PLA_KEYSTORE_FILE")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("PLA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PLA_KEY_ALIAS")
                keyPassword = System.getenv("PLA_KEY_PASSWORD") ?: System.getenv("PLA_KEYSTORE_PASSWORD")
            }
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (System.getenv("PLA_KEYSTORE_FILE").isNullOrBlank())
                signingConfigs.getByName("debug")
            else
                signingConfigs.getByName("plaRelease")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { viewBinding = true }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += setOf(
                "META-INF/NOTICE.md",
                "META-INF/LICENSE.md",
                "META-INF/LICENSE",
                "META-INF/NOTICE",
                "META-INF/INDEX.LIST",
                "META-INF/DEPENDENCIES"
            )
        }
    }
}

// Samakan nama berkas APK dengan pola ronde sebelumnya:
// app-arm64-v8a-release.apk (g64) & app-armeabi-v7a-release.apk (g32).
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            (output as com.android.build.api.variant.impl.VariantOutputImpl).outputFileName =
                "PLA-Manajer-C30-32bit.apk"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.activity:activity-ktx:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("androidx.media:media:1.7.0")
    // Chrome Custom Tabs: langkah MASUK akun layanan cloud (Google
    // Drive & Microsoft OneDrive) tidak boleh di WebView tertanam —
    // Google/Microsoft melarang masuk dari WebView (disallowed_useragent)
    // sehingga pengguna mendarat di halaman pencarian/berita, bukan
    // pemilih akun. Custom Tab memakai sesi peramban sungguhan.
    implementation("androidx.browser:browser:1.8.0")
    // Mesin FFmpeg per varian (lihat blok productFlavors di atas).
    "g32Implementation"("com.arthenica:mobile-ffmpeg-full-gpl:4.4.LTS")
    // PLA TXT ke PDF: PdfBox-Android — pustaka PDF MURNI JAVA (tanpa
    // pustaka native), jadi berjalan sama di varian g64 (arm64) maupun
    // g32 (armeabi-v7a/Realme C30) dan TIDAK melewati penjaga
    // FfmpegSupport. Dipakai untuk MEMBUAT PDF teks sungguhan (bisa
    // dipilih/dicari teksnya) sekaligus MEMBACA KEMBALI isinya
    // (verifikasi header + jumlah halaman, dan ekstraksi teks untuk
    // menyunting PDF hasil buatan fitur ini sendiri).
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    // Pemisah Suara Mode Lanjutan (meniru mekanisme SplitAudio, MIT):
    // dua jalan mendapatkan hak shell untuk pembantu perute suara.
    // - Shizuku API (Maven Central): bila pengguna memasang Shizuku.
    // - libadb-android (JitPack; lisensi ganda GPL-3.0/Apache-2.0,
    //   dipakai di bawah Apache-2.0): klien ADB bawaan ke HP sendiri
    //   lewat debugging nirkabel — jalan utama, tanpa memasang apa pun.
    // - Conscrypt: penyedia TLS yang dibutuhkan libadb-android.
    // Ketiganya murni Java (tanpa pustaka native per-ABI), jadi aman di
    // kedua flavor g64 dan g32; gerbang Android 12+ untuk fitur ini
    // diperiksa saat berjalan, bukan saat build.
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("com.github.MuntashirAkon:libadb-android:3.1.1")
    implementation("org.conscrypt:conscrypt-android:2.5.3")
}