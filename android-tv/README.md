# KaraokeKreasi TV (APK Android TV)

WebView layar penuh ke https://kreasiapps.github.io/KaraokeKreasi/
Java murni, tanpa dependensi. Package `com.kreasiapps.karaokekreasi.tv`,
versi 1.0.2 (versionCode 3), minSdk 23, targetSdk 34.

## Fitur TV

- Muncul di launcher Android TV (leanback) dengan banner 320×180,
  tetap bisa dipasang di TV box biasa.
- Layar penuh immersive, layar tidak tidur selama aplikasi terbuka.
- D-pad: navigasi fokus (situs mengaktifkan mode APK TV dari
  user-agent `KaraokeKreasiTV/1.0` — fokus oranye besar).
- Back: menutup modal/skor di web dulu, dua kali untuk keluar.
- Tombol media remote: play/pause, next, previous (ulang lagu),
  Menu membuka QR Remote.
- Video YouTube bisa layar penuh (custom view WebChromeClient).
- Mic colokan/USB: izin `RECORD_AUDIO` diminta Android saat tombol
  "Gunakan mic colokan" di web ditekan; WebView hanya mengizinkan
  audio capture untuk origin kreasiapps.github.io.
- Halaman error + tombol Coba lagi bila internet TV putus.

Cari lagu paling enak lewat QR Remote dari HP — ketik di TV itu
menyiksa, jadi memang itu jalur utamanya.

## Build

```bash
bash build-apk-manual.sh
# hasil: app/build/manual/karaokekreasi-tv-v1.0.2.apk
```

Bertanda tangan kunci debug di `~/.android/debug.keystore` (VM Muse).
Versi berikutnya yang dibangun dengan kunci yang sama bisa menimpa
instalasi ini. Kalau nanti ganti keystore rilis, APK lama harus
di-uninstall dulu sekali.

## Pasang di TV

- Lewat HP Monitor / file manager TV: salin APK ke TV, buka, izinkan
  "install dari sumber tidak dikenal" bila diminta.
- Lewat ADB: `adb connect <ip-tv>:5555 && adb install -r karaokekreasi-tv-v1.0.2.apk`
