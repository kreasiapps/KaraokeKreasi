# 🎤 KaraokeKreasi

**Karaoke dari YouTube tanpa login — antrean rapi, HP jadi remote sekaligus mikrofon.**

Buka, cari lagu, nyanyi. Tanpa daftar, tanpa akun, tanpa API key.
Bagian dari [Kreasi Apps](https://kreasiapps.github.io/) oleh Budijoi.

▶️ **Coba langsung:** https://kreasiapps.github.io/KaraokeKreasi/

![KaraokeKreasi tema gelap hitam+biru](screenshots/utama-gelap.svg)

## Fitur

- **Cari lagu karaoke tanpa API key** — hasil disaring ke versi karaoke
  (Shorts, reaction, tutorial, dan klip pendek dibuang), dengan pilihan
  nada **pria / wanita / duet**, toggle "karaoke saja", dan panduan vokal.
  Tempel tautan YouTube atau video ID langsung juga bisa.
- **Antrean lagu** — lagu berikutnya jalan sendiri begitu lagu sekarang
  selesai, lengkap dengan kartu "Berikutnya" di panggung. Mode
  **Prioritas** menyalip antrean dan jalan setelah lagu yang sedang
  diputar. Nama penyanyi diisi dari HP remote supaya giliran jelas.
- **Populer di Indonesia** (36 lagu pilihan) dan **Buku Lagu**
  (67 artis, bisa disaring nama/genre).
- **Favorit & sering diputar** tersimpan di browser (localStorage).
- **QR Remote** — pindai kode dengan kamera HP, HP itu jadi remote
  untuk layar utama: cari lagu, isi antrean/prioritas, putar-jeda,
  lagu berikutnya, ulang dari awal, volume, favorit, dan nilai
  penampilan. Tanpa server sendiri (PeerJS/WebRTC), kode ruangan
  bisa diganti kapan saja dan tautan lama langsung tidak berlaku.
- **Mikrofon colokan** — headset ber-mic (jack combo 3,5 mm/TRRS)
  atau mic USB yang dicolok ke perangkat layar utama bisa langsung
  jadi mic karaoke: pilih perangkatnya di panel Mikrofon, tekan
  **Gunakan mic colokan**, izin mic diminta browser/Android.
  Tanpa jeda Wi-Fi, diproses echo/reverb/limiter yang sama.
- **Mikrofon HP** — dari halaman remote, HP bisa jadi mic karaoke.
  Suara dikirim WebRTC ke layar utama lalu diproses WebAudio:
  volume per mic, echo, reverb ruangan, dan limiter anti-pecah.
  Beberapa HP bisa jadi mic sekaligus buat duet. Ada jeda kecil khas
  Wi-Fi dan risiko feedback dari speaker TV — mic dekat mulut,
  HP agak jauh dari speaker, headset paling enak.
- **Audio & Tempo** — tempo 75%–125% lewat player resmi YouTube dan
  tombol cari versi nada lain. Geser nada (pitch) langsung tidak
  diizinkan player resmi YouTube, jadi tidak dipalsukan.
- **Mode TV** — app-shell satu layar tanpa scroll halaman, navigasi
  D-pad spasial dengan fokus biru besar, tombol warna remote
  (merah Cari, hijau QR, kuning Prioritas, biru Buku Lagu),
  tombol Menu membuka QR Remote, tombol media untuk putar/jeda
  dan lagu berikutnya. Ada APK Android TV di folder
  [`android-tv/`](android-tv/).
- **Tema gelap hitam+biru** dan tema terang krem-oranye khas Kreasi,
  skor penampilan seru-seruan, dan pintasan keyboard:
  Spasi putar/jeda · N berikutnya · / cari · Q QR Remote ·
  B Buku Lagu · F mode TV.

## Screenshot

| Pencarian lagu | QR Remote |
|---|---|
| ![Modal pencarian dengan filter nada](screenshots/pencarian.svg) | ![Modal QR Remote](screenshots/qr-remote.svg) |

| HP jadi remote + mikrofon | Ukuran layar TV (960×540) |
|---|---|
| ![Halaman remote di HP](screenshots/hp-remote.svg) | ![Layout satu layar di ukuran TV](screenshots/mode-tv.svg) |

![Tema terang](screenshots/utama-terang.svg)

## Cara pakai

1. Buka https://kreasiapps.github.io/KaraokeKreasi/ di TV, laptop,
   atau HP.
2. Cari lagu lewat menu **Cari Lagu**, **Populer**, atau **Buku Lagu**,
   lalu tekan **▶ Putar** untuk langsung, **+ Antrean** untuk giliran
   berikutnya, atau **⚡ Prioritas** untuk menyalip antrean.
3. Mau ramai-ramai? Tekan **QR & Mic**, pindai kodenya dengan HP
   teman-temanmu — mereka bisa ikut mengisi antrean dari HP
   masing-masing, bahkan menjadikan HP-nya mikrofon.

## Teknologi

Satu file `index.html` mandiri, tanpa build dan tanpa framework.

- Player resmi **YouTube IFrame API** (fallback embed
  `youtube-nocookie` bila API gagal termuat).
- Pencarian lewat layanan publik **Piped/Invidious** yang mengizinkan
  CORS, dicoba berurutan. Kalau semuanya sedang tumbang, tempel
  tautan YouTube langsung tetap bisa.
- Remote & mikrofon memakai **PeerJS (WebRTC)** — signaling cloud
  PeerJS, audio mic mengalir langsung antar-perangkat.
- Antrean, favorit, riwayat, dan pengaturan tersimpan di
  **localStorage** per browser/per origin. Tidak ada data yang
  dikirim ke server KaraokeKreasi (memang tidak ada servernya).

## Menjalankan sendiri

```bash
# cukup buka file-nya, atau sajikan folder ini:
python3 -m http.server 8000
# lalu buka http://localhost:8000
```

Catatan: QR Remote, Mikrofon HP, dan Mikrofon colokan hanya berfungsi penuh setelah
halaman dipasang online lewat HTTPS (mis. GitHub Pages), bukan dari
file lokal — HP harus bisa membuka tautan remote-nya.

Deploy ke GitHub Pages: pasang `index.html` ini di repo Pages
(mis. folder `KaraokeKreasi/`), selesai. Versi live saat ini
dipasang persis seperti itu di
[kreasiapps.github.io/KaraokeKreasi](https://kreasiapps.github.io/KaraokeKreasi/).

## APK Android TV

Folder [`android-tv/`](android-tv/) berisi aplikasi WebView layar
penuh ke situs live-nya: muncul di launcher Android TV (leanback),
D-pad, tombol media, tombol warna, dan Back yang menutup modal
dulu sebelum keluar. Lihat
[`android-tv/README.md`](android-tv/README.md) untuk cara build-nya.

## Catatan & batasan

- Video diputar dengan player resmi YouTube; tidak ada video yang
  disimpan di server mana pun. Sebagian pemilik video melarang
  pemutaran di luar YouTube — aplikasi memberi tahu lalu melompat
  ke antrean berikutnya.
- Mikrofon HP bergantung pada jaringan: HP dan layar utama sebaiknya
  di Wi-Fi yang sama. Jaringan yang sangat ketat (NAT simetris tanpa
  TURN) bisa gagal menyambungkan mic walaupun remote datanya jalan.
- KaraokeKreasi tidak berafiliasi dengan YouTube. Nama artis dan
  judul lagu di daftar Populer/Buku Lagu adalah milik pemiliknya
  masing-masing; daftar itu hanya menjalankan pencarian karaoke.

## Struktur repo

```
index.html          aplikasi web (satu file)
screenshots/        tangkapan layar README (SVG, PNG tertanam)
android-tv/         APK Android TV (WebView + D-pad)
```

---

Dibuat untuk nyanyi bareng keluarga dan teman — antrean rapi,
semua kebagian giliran. 🎶
