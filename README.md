# CyraWare

Kumpulan aplikasi Android offline buatan Wawan & Cyra, satu repo, satu aplikasi satu folder.

## Aplikasi

- **CyraScan** (`CyraScan/`) — Scanner dokumen offline versi lite, pengganti CamScanner untuk pemakaian pribadi. Pure Kotlin, tanpa iklan, tanpa cloud, tanpa akun. APK debug dibangun otomatis oleh GitHub Actions setiap push ke main yang menyentuh `CyraScan/`. Ambil APK-nya dari tab Actions, artifact "CyraScan-APK".
- **CyraNote** (`CyraNote/`) — Belum dibuat, menyusul.

## Struktur

```
CyraWare/
  CyraScan/   # proyek Gradle CyraScan (app, build.gradle, settings.gradle)
  CyraNote/   # menyusul
  .github/workflows/build-cyrascan.yml
```
