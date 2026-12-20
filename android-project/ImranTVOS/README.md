# IMRAN HOME – IMRAN TV OS V1

Projek Android TV natif menggunakan **Kotlin** dan **Jetpack Compose**, dibina khusus sebagai skrin utama (Home Launcher) untuk **Tanix TX6 (Android 9 / API 28)**.

> **Penafian Penting:** IMRAN HOME V1 ialah **aplikasi pelancar Android TV (launcher)** yang berjalan di atas Android 9 asal. Ia **bukan** sistem operasi penuh, tidak memadam Android asal, tidak mengubah partition sistem, kernel, bootloader, dan tidak memerlukan akses **root**. Aplikasi ini juga **tiada semakan kuki (cookies)**, tiada skrin log masuk, dan terus dibuka ke skrin utama.

## 1. Spesifikasi Peranti Sasaran

- **Model:** Tanix TX6
- **Sistem Android:** Android 9 (API 28 minimum)
- **Pemproses:** Allwinner H6 (4 teras ARM Cortex-A53)
- **GPU:** ARM Mali-T720 MP2
- **RAM:** 4 GB
- **Storan:** 55.26 GB
- **Resolusi:** 1920 × 1080 (Landskap)

## 2. Komponen Utama

1. **IMRAN BOOT (`BootScreen.kt`)**: Animasi permulaan dalam aplikasi sahaja (tidak menggantikan boot animation firmware sistem).
2. **IMRAN HOME (`HomeScreen.kt`)**: Logo IMRAN TV OS, tarikh & masa semasa, status rangkaian Wi-Fi, ringkasan peranti, aplikasi kerap digunakan, pintasan IMRAN AI, pustaka aplikasi, cadangan, dan tetapan.
3. **IMRAN APP LIBRARY (`AppLibraryScreen.kt`)**: Mengesan aplikasi terpasang secara automatik melalui `PackageManager`, paparan grid, carian aplikasi, dan sokongan D-pad penuh.
4. **IMRAN SETTINGS (`SettingsScreen.kt`)**: Pilihan tema, tahap animasi (ringan untuk Mali-T720), bunyi navigasi, bar info sistem, maklumat peranti dan versi aplikasi. Tidak berpura-pura mengubah tetapan sistem Android tanpa kebenaran.
5. **IMRAN AI (`ImranAiScreen.kt` + `AiProvider.kt`)**: Antara muka mesra TV dengan input teks, mikrofon pilihan (`RecognizerIntent`), dan antara muka `AiProvider` yang boleh ditukar penyedia tanpa memasukkan API Key terus ke dalam kod aplikasi.

## 3. Arahan Membina Fail APK

### Cara A — Automatik melalui GitHub Actions (Tanpa Pasang Android Studio)
1. Segerakkan (push) repositori ini ke **GitHub**.
2. Buka tab **Actions** pada repositori GitHub anda.
3. Pilih aliran kerja **Build IMRAN HOME APK (Tanix TX6)** dan tekan **Run workflow** (atau ia berjalan automatik setiap kali fail `android-project/` dikemas kini).
4. Setelah selesai, muat turun fail **`IMRAN-HOME-V1-TanixTX6.apk`** di bahagian **Artifacts**.
5. Hantar fail `.apk` tersebut ke Tanix TX6 melalui USB / ADB — ia **tiada semakan kuki (cookies)** dan terus dibuka ke skrin utama!

### Cara B — Android Studio di Komputer
1. Pasang **Android Studio Iguana / Jellyfish atau lebih baharu**.
2. Pilih **Open** dan buka folder `ImranTVOS`.
3. Tunggu proses **Gradle Sync** selesai (Android SDK 34 & JDK 17 diperlukan).
4. *(Pilihan)* Salin `local.properties.example` ke `local.properties` dan tetapkan `IMRAN_AI_BASE_URL` ke pelayan proksi HTTPS IMRAN AI anda.
5. Bina APK debug:
   - Melalui menu: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
   - Atau terminal: `gradle assembleDebug`
6. Fail APK akan dihasilkan di:
   `app/build/outputs/apk/debug/app-debug.apk`

## 4. Pemasangan pada Tanix TX6 (Android 9)

Aktifkan **USB Debugging / ADB** pada Tanix TX6, kemudian jalankan:

```bash
adb connect <IP_TANIX_TX6>:5555
adb install -r IMRAN-HOME-V1-TanixTX6.apk
```

Selepas pemasangan, tekan butang **Home** pada alat kawalan jauh dan pilih **IMRAN HOME** sebagai pelancar pilihan (atau buka dari senarai aplikasi).

## 5. Pengesahan Tiada Semakan Kuki (Cookies)
- Tiada `WebView` dan tiada skrin log masuk.
- `OkHttpClient` ditetapkan secara eksplisit kepada `CookieJar.NO_COOKIES`.
- Semua tetapan disimpan secara tempatan melalui Jetpack DataStore.
