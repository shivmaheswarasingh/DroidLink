# DroidLink Android — v0.2.0

Prototype UI Android untuk skenario pengujian:
- Samsung Galaxy Note 20: perangkat pengendali
- Samsung Galaxy S26: perangkat tujuan

## Yang tersedia pada versi ini
- Dashboard fitur.
- Tab Beranda, Perangkat, dan Keamanan.
- Rancangan pairing dengan kode.
- Status dan penjelasan fitur yang belum aktif.
- Struktur Kotlin + Jetpack Compose.

## Belum tersedia
Aplikasi belum melakukan pairing, transfer file, mirroring, remote control, atau koneksi internet. Tombol Hubungkan masih placeholder. ZIP ini adalah source project, bukan APK yang sudah dikompilasi.

## Cara membuka dan membuat APK
1. Ekstrak ZIP.
2. Buka folder proyek dengan Android Studio.
3. Tunggu Gradle Sync.
4. Sambungkan HP melalui USB atau gunakan emulator.
5. Pilih Run untuk memasang prototype.
6. Untuk APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

## Arsitektur yang direncanakan
- Android client Kotlin/Compose.
- Pairing berbasis kode sekali pakai dan persetujuan di kedua perangkat.
- Backend signaling untuk koneksi internet.
- WebRTC data channel untuk transfer peer-to-peer, dengan TURN relay bila jaringan tidak memungkinkan koneksi langsung.
- TLS, token sesi singkat, daftar perangkat tepercaya, dan pencabutan akses.

## Tahapan implementasi berikutnya
1. Implementasi pairing lokal dan transfer file menggunakan Android Storage Access Framework.
2. Implementasi koneksi lintas internet dengan backend signaling dan WebRTC/TURN.
3. Media browser dengan izin media yang sesuai versi Android.
4. Screen mirroring memakai MediaProjection dan prompt persetujuan sistem pada perangkat tujuan.
5. Notifikasi melalui Notification Listener yang diaktifkan pengguna.
6. SMS hanya sesuai izin Android dan kebijakan distribusi.
7. Remote input hanya dengan mekanisme Android yang sah, transparan, dan diaktifkan pengguna; tidak ada kontrol tersembunyi.

## Catatan kebijakan Android
Remote control penuh tidak dijamin tersedia pada semua perangkat. Android membatasi akses layar, input, SMS, notifikasi, dan aplikasi latar belakang. Fitur tertentu mungkin memerlukan Accessibility Service, MediaProjection, izin runtime, atau distribusi di luar Google Play sesuai kebijakan.
