# CyraScan

Scanner dokumen offline versi lite, pengganti CamScanner untuk pemakaian pribadi.
Pure Kotlin, tanpa iklan, tanpa cloud, tanpa akun.

## Pipeline 1 — Scanner

Kamera/galeri, sudut auto klasik (OpenCV) plus geser manual 4 titik, luruskan ukuran asli,
rotate 90 derajat, mode Original / Clear / Grayscale / Fotocopy,
simpan base di history (nama auto tanggal, bisa rename, hapus permanen),
ekspor JPG/PNG ke Downloads.

## Pipeline 2 — Document Management

Buat PDF dari banyak gambar (fit A4 di sini, urutan bisa digeser),
split PDF semua halaman, gabung PDF utuh,
resize preset DPI: Micro 100, Low 150, Normal 200, High 300, Mega 400.
Sumber file dari file picker atau langsung dari history scanner.

## Build

APK debug dibangun otomatis oleh GitHub Actions setiap push ke main.
Ambil APK-nya dari tab Actions, artifact "CyraScan-APK", lalu install manual (sideload).
Target perangkat: Mi 10T Pro (arm64-v8a).
