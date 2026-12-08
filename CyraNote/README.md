# CyraNote

Aplikasi catatan minimalis untuk Android, ditulis dengan Kotlin dan Jetpack Compose.
Bagian dari [CyraWare](../README.md), terpisah dari CyraScan.

## Konsep

Satu area mengetik bebas, dengan tiga opsi penyimpanan:

- **Save** — simpan ke database internal aplikasi.
- **Save As** — simpan sebagai entri catatan baru di aplikasi.
- **Export** — simpan menjadi file teks `.txt` atau Markdown `.md` ke penyimpanan
  perangkat menggunakan Android Storage Access Framework.

Offline, tanpa akun, tanpa iklan, tanpa internet.

## Status

Tahap 1: struktur dasar proyek dan tampilan editor teks.
Tombol Save, Save As, dan Export sudah tampil di antarmuka, tetapi fungsi
penyimpanannya belum aktif. Fungsi tersebut dikerjakan pada tahap berikutnya.

## Tahap berikutnya

1. Save ke database internal aplikasi.
2. Save As sebagai entri baru.
3. Export `.txt` / `.md` lewat Storage Access Framework.
