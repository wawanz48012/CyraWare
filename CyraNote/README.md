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

Tahap 2: layar utama 3 lapis — header CyraNote dengan ikon tema di kanan,
search bar di bawahnya, dan list bar catatan di bawah search. Ikon tema
membuka pop-up palet warna di tengah layar: blank, pink, oranye, kuning,
hijau, biru, ungu, hitam, abu, dan putih, tanpa nama warna di dalam
pilihannya. Tombol Konfirmasi menjalankan filter warna dan menutup pop-up;
blank menampilkan semua catatan. Tap tahan
pada bar catatan membuka menu dengan empat opsi: Pin/Unpin, Delete,
Export, dan Tema. Tema membuka pop-up palet warna yang sama untuk mengubah
warna catatan itu saja, lalu Konfirmasi menerapkan dan menutup pop-up.
Export menyimpan catatan sebagai file `.txt` lewat Android
Storage Access Framework. Tombol `+` di kanan bawah list membuka editor
catatan baru.

Editor memakai autosave: satu karakter saja yang diketik langsung tersimpan
menjadi catatan di penyimpanan internal aplikasi, jadi menekan back atau
menutup aplikasi tidak menghilangkan catatan itu. Judul catatan diambil dari
baris pertama, isi berikutnya menjadi body. Menghapus seluruh teks di editor
menghapus catatan autosave yang sedang ditulis.

## Tahap berikutnya

1. Save ke database internal aplikasi.
2. Save As sebagai entri baru.
3. Export `.txt` / `.md` lewat Storage Access Framework.
