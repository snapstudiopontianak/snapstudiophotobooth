# Snap Photobooth (Android)

## Build APK
**Cara 1 - GitHub Actions (tanpa install apa pun):** upload isi folder ini ke repo GitHub baru -> tab Actions -> "Build APK" -> unduh artifact `photobooth-apk` (app-debug.apk).
**Cara 2 - Android Studio:** `npm install && npm run sync`, buka folder `android/`, Build > Build APK.

## Setup Google Drive (sekali)
1. console.cloud.google.com -> buat project -> aktifkan Google Drive API.
2. OAuth consent screen: tipe External, **Publish app** (agar token tidak kedaluwarsa 7 hari). Scope drive.file tidak perlu verifikasi.
3. Credentials -> Create OAuth client ID -> tipe **TVs and Limited Input devices**.
4. Di aplikasi: Pengaturan -> isi Client ID & Secret -> Hubungkan Google Drive -> buka google.com/device di HP lain dan masukkan kode.

## Kamera
Pengaturan -> pilih kamera. Mirrorless Sony A6000 / Canon: sambungkan lewat HDMI capture (UVC) ke port USB OTG tablet, lalu pilih di daftar kamera.

## Print
Memakai Print Service Android (WiFi/Mopria/plugin vendor, mis. Canon Print Service). Printer Bluetooth butuh plugin print dari vendor printernya.
