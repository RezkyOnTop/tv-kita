# Arsitektur TV Kita

TV Kita adalah aplikasi Android tunggal tanpa backend. Semua data channel berasal dari file bawaan dan playlist M3U publik, lalu disimpan sebagai cache lokal.

## Alur data

```text
assets/channels.json ─┐
                      ├─> ChannelRepository.loadInitial() ─> HomeViewModel ─> HomeScreen
SharedPreferences ────┘                │
                                       ├─> ChannelRepository.refresh()
                                       │      ├─ unduh iptv-org + dhanytv
                                       │      ├─ M3uParser.parse()
                                       │      ├─ ChannelMerger.merge()
                                       │      └─ simpan cache
                                       │
                                       └─> ChannelPlayer.play()
                                              ├─ URL utama
                                              └─ URL cadangan
```

## Modul

| Lokasi | Tanggung jawab |
| --- | --- |
| `data/Channel.kt` | Model channel: identitas, URL utama, header, daftar cadangan, header cadangan, alias nama |
| `data/RemoteChannel.kt` | Model hasil parse M3U |
| `data/M3uParser.kt` | Parse `#EXTINF`, `#EXTGRP`, `#EXTVLCOPT`, `#EXTHTTP`, serta atribut `http-*` |
| `data/ChannelName.kt` | Normalisasi nama dan pembuatan key pencocokan |
| `data/ChannelMerger.kt` | Cocokkan channel bawaan dengan channel remote, tambah cadangan maksimal lima |
| `data/ChannelJson.kt` | Encode dan decode `channels.json` serta cache |
| `data/ChannelRepository.kt` | Muat data awal, gabungkan cache, unduh playlist, simpan cache |
| `data/FavoritesStore.kt` | Antarmuka penyimpanan favorit |
| `ui/HomeViewModel.kt` | State beranda, pengelompokan section, favorit, refresh |
| `ui/HomeScreen.kt` | Daftar channel, fokus D-pad, tombol favorit |
| `ui/PlayerScreen.kt` | Player fullscreen, lifecycle, ganti channel dengan atas/bawah |
| `ui/SettingsScreen.kt` | Versi aplikasi dan refresh manual |
| `player/ChannelPlayer.kt` | ExoPlayer, pemilihan stream, fallback saat error |
| `MainActivity.kt` | Perakitan repository, ViewModel, navigasi layar |

## Pemuatan awal

`HomeViewModel` memanggil `loadInitial()` di `viewModelScope`. `ChannelRepository.loadInitial()` berjalan di `Dispatchers.Default` dan melakukan:

1. Baca `assets/channels.json`.
2. Baca cache dari `SharedPreferences` bila ada.
3. Pakai channel bawaan sebagai sumber identitas dan URL utama.
4. Ambil daftar cadangan dan header cadangan dari cache untuk channel dengan `id` yang sama.

Dengan urutan ini, channel bawaan tetap menjadi acuan walaupun cache berisi data lama. Kalau file bawaan gagal dibaca, cache dipakai sebagai fallback. Kalau cache juga tidak ada, daftar kosong.

## Refresh otomatis

`MainActivity` memanggil `refresh()` sekali saat composable pertama kali aktif. Refresh juga bisa dijalankan dari layar Pengaturan.

`ChannelRepository.refresh()` berjalan di `Dispatchers.Default`:

1. Panggil `loadInitial()` untuk mendapatkan basis data terbaru.
2. Unduh setiap URL di `DEFAULT_REFRESH_URLS`. Kegagalan satu URL tidak menghentikan URL lain.
3. Parse setiap body M3U. Body yang gagal di-parse dianggap kosong.
4. Jalankan `ChannelMerger.merge()`.
5. Simpan hasil sebagai JSON di `SharedPreferences`.

Pengunduhan memakai OkHttp di `Dispatchers.IO` dengan timeout koneksi 15 detik dan timeout baca 20 detik. Pekerjaan CPU, termasuk parse dan encode JSON, tetap di `Dispatchers.Default`.

## Pencocokan nama

`ChannelName.normalize()` melakukan:

1. Ubah ke huruf kecil.
2. Buang isi tanda kurung dan kurung siku.
3. Pecah pada karakter non-alfanumerik.
4. Buang token kualitas seperti `hd`, `fhd`, `1080p`, `720p`, dan `geo`.

`ChannelMerger` menormalisasi seluruh nama remote satu kali per refresh, lalu mencocokkannya dengan set key dari `name` dan `aliases` setiap channel bawaan. Hasilnya dipakai untuk menambah URL cadangan. Channel bawaan yang tidak cocok tetap tampil.

## Cache

Kunci `channels_cache` menyimpan JSON hasil merge. Kunci `favorites` menyimpan set id channel favorit. Keduanya berada di `SharedPreferences` bernama `tvkita`.

Cache dapat berisi URL cadangan lama yang sudah mati. Karena itu, URL utama selalu diambil dari file bawaan, bukan dari cache, dan refresh berikutnya menambahkan kandidat baru.

## Pemutaran dan fallback

`Channel.playStreams()` menyusun urutan:

1. URL utama beserta header-nya.
2. Setiap URL cadangan beserta `backupHeaders` bila ada.

`ChannelPlayer` memakai Media3 ExoPlayer dengan `DefaultHttpDataSource`. Saat `onPlayerError` dipanggil, player maju ke stream berikutnya. Kalau semua stream gagal, layar menampilkan pesan bahwa channel tidak tersedia. Saat playback mencapai `STATE_READY`, pesan error dibersihkan.

Header dari playlist, terutama `User-Agent` dan `Referer`, diteruskan ke `DefaultHttpDataSource.Factory`.

## Threading

| Pekerjaan | Dispatcher |
| --- | --- |
| Baca asset, decode JSON, parse M3U, merge, encode cache | `Dispatchers.Default` |
| HTTP playlist | `Dispatchers.IO` |
| State ViewModel | `viewModelScope` |
| UI dan fokus | Main thread |

Perubahan penting di versi 1.0.1: seluruh pekerjaan playlist dipindahkan dari main thread ke dispatcher di atas. Sebelumnya, normalisasi nama untuk sekitar 2.500 channel remote memblokir main thread dan memicu ANR di perangkat RAM kecil.

## Arah tampilan

Pembacaan desain: penjelajah channel TV untuk ruang keluarga Indonesia, dengan antarmuka gelap, fokus tombol yang jelas, dan satu warna aksen.

Dial: ENERGY 1 / RHYTHM 2 / MOTION 1.

- Latar `#0A0E14` dan permukaan `#151B24` dipakai karena aplikasi TV dipakai di ruangan gelap dan konten video menjadi fokus utama.
- Biru `#5AA9FF` hanya untuk fokus dan aksi utama, sehingga posisi remote selalu terbaca.
- Emas `#F2C14E` hanya untuk status favorit, bukan hiasan.
- Roboto dipakai karena font sistem Android, tidak menambah ukuran APK, dan tetap tajam di 720p.
- Kartu 260 x 150 dp memberi empat kartu terlihat per baris di 720p, dengan sasaran tombol yang besar untuk remote.
- Tanpa shadow, gradient kartu, atau animasi loop. Fokus berubah langsung supaya navigasi remote tetap ringan.
- Scrim gelap di layar pemutar hanya dipakai untuk menjaga judul channel dan petunjuk tombol tetap terbaca di atas video terang.

## Pengujian

Tes unit memakai JUnit 4 dan `kotlinx-coroutines-test`. Cakupannya:

- `M3uParserTest`: atribut, header, dan baris rusak.
- `ChannelNameTest`: normalisasi dan pencocokan alias.
- `ChannelMergerTest`: penambahan cadangan, batas jumlah, header, dan deduplikasi.
- `ChannelRepositoryTest`: cache, fallback saat satu sumber gagal, dan pemrosesan di luar main thread.
- `HomeViewModelTest`: section favorit, toggle favorit, refresh berhasil dan gagal.

Jalankan dengan:

```bash
./gradlew :app:testDebugUnitTest
```
