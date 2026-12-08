# CyraNote

Aplikasi catatan minimalis untuk Android, ditulis dengan Kotlin dan Jetpack Compose.
Bagian dari [CyraWare](../README.md), terpisah dari CyraScan.

## Konsep

Satu area mengetik bebas dengan autosave ke penyimpanan internal aplikasi,
tanpa tombol Save dan Save As, plus satu opsi keluar:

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
Export bisa memilih file `.txt` atau Markdown `.md` lewat Android
Storage Access Framework. Tombol `+` di kanan bawah list membuka editor
catatan baru.

Editor memakai autosave: satu karakter saja yang diketik langsung tersimpan
menjadi catatan di penyimpanan internal aplikasi, jadi menekan back atau
menutup aplikasi tidak menghilangkan catatan itu. Tulisan di atas editor
adalah Subject atau judul catatan dan bisa diganti user; kalau Subject
dikosongkan, judul diambil dari baris pertama isi catatan. Menghapus Subject
dan seluruh teks di editor menghapus catatan autosave yang sedang ditulis.
Di kanan Subject ada ikon tema dan ikon titik tiga paling kanan. Ikon tema
mengubah warna tema catatan ini, yang berubah hanya header dan footer
editor, body catatan tetap putih. Menu titik tiga berisi Temukan untuk
mencari kata di dalam catatan, Kunci untuk mengunci catatan agar harus
dibuka kuncinya lagi di menu yang sama sebelum bisa diedit, Select All
untuk memilih seluruh teks agar bisa dihapus dengan backspace keyboard,
Export, Warp untuk word wrap teks membungkus ke baris bawah, dan Size
dengan lima pilihan ukuran line catatan ini: Tiny, Small, Normal, Big,
dan Giant. Body catatan mempunyai lignes tipis opacity rendah sesuai
warna tema, spacing antar baris sekitar 4px, dengan jarak mengikuti ukuran line Size; saat Warp mati
lignes memanjang mengikuti catatan yang sangat panjang ke kanan, saat
Warp aktif teks membungkus menyatu ke bawah dalam satu baris yang sama,
sehingga lignes hanya digambar sekali di paling bawah baris itu. Footer editor berisi hitungan karakter serta tombol undo dan
redo untuk riwayat teks catatan. Header dan accordion dibuat 75% dari
tinggi sebelumnya, footer 50%, agar body catatan lebih lega. Di bawah tengah header ada accordion
berupa lingkaran kecil dengan v di dalamnya; background accordion adalah
turunan warna tema yang lebih gelap dari header dan footer, bukan putih,
dan tap lingkaran itu membuka atau menutup accordion. Isi accordion adalah
item persegi berisi icon saja untuk potong, salin, tempel, bold, italic,
tab indentasi, numbering, bullet, dan checkbox, yang bisa di-slide ke
kanan dan kiri secara infinite loop. Bold
membungkus teks terpilih dengan penanda `**`, italic dengan penanda `*`.

## Tahap berikutnya

1. Export `.txt` / `.md` dari editor lewat Storage Access Framework.
