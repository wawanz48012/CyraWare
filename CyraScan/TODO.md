# Rencana CyraScan

Catatan rencana perbaikan, dikerjakan satu per satu setelah tes pertama di perangkat asli.
Urutan di bawah ini urutan prioritas.

## Setelah tes pertama di Mi 10T Pro

- [ ] **Orientasi EXIF**: foto kamera/galeri bisa tampil miring karena orientasi EXIF belum dibaca saat decode. Perbaiki supaya foto selalu tegak.
- [ ] **Hemat RAM (puncak pemakaian)**: sekarang foto dimuat ukuran penuh dan mode Clear menyalin gambar berkali-kali (channel LAB, peta bayangan, konversi float), puncaknya ratusan MB. Kecilkan gambar ke sisi panjang sekitar 2000 piksel sebelum diproses supaya aman di HP RAM 3 GB. Target pemakaian: HP operasional bekas midrange 2018 (Android 8, RAM 3/32 atau 4/64).
- [ ] **Preset Mega 400 dpi**: beri peringatan atau kunci di HP RAM kecil, karena satu halaman A4 400 dpi sekitar 60 MB sekali muat.
- [ ] **Filter race**: ganti mode cepat-cepat bisa membuat hasil lama menimpa hasil terbaru. Pastikan hanya hasil terakhir yang tampil.
- [ ] **Cek hasil OpenCV init**: hasil `OpenCVLoader.initLocal()` belum diperiksa; kalau gagal, tampilkan pesan jelas, bukan crash diam-diam.
- [ ] **Pemulihan history**: kalau `index.json` rusak, history belum punya jalur pemulihan. Minimal: jangan crash, mulai dari daftar kosong.

## Adaptasi HP spek rendah

- [ ] Lepas bitmap lama begitu bitmap baru jadi (jangan pegang base + hasil bersamaan lebih lama dari perlu).
- [ ] Pertimbangkan dukungan 32-bit (armeabi-v7a) kalau targetnya HP Android Go; APK sekarang hanya arm64-v8a. HP bekas midrange 2018 umumnya 64-bit, jadi ini hanya perlu kalau target berubah.

## Masih pertanyaan terbuka

- [ ] Mode Clear perlu sharpening ringan atau dibiarkan lembut? (Belum diputuskan.)
