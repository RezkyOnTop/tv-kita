# Changelog

Format mengikuti [Keep a Changelog](https://keepachangelog.com/id/1.1.0/) dan [Semantic Versioning](https://semver.org/lang/id/).

## [Unreleased]

## [1.0.1] - 2026-12-09

### Fixed

- Refresh playlist tidak lagi berjalan di main thread, sehingga aplikasi tidak memicu ANR saat cold start.
- Pencocokan nama channel menghitung normalisasi sekali per refresh, bukan berulang untuk setiap pasangan channel dan sumber.
- Cache dan hasil merge diproses di `Dispatchers.Default`.

### Changed

- Tampilan beranda, pengaturan, dan pemutar diperbarui: kartu channel lebih ringkas, fokus D-pad lebih jelas, dan petunjuk tombol lebih mudah dibaca di 720p.
- Build release memakai R8 dan resource shrinking.
- Repo dilengkapi README, panduan kontribusi, CI, dan dokumentasi arsitektur.

## [1.0.0] - 2026-12-09

### Added

- Daftar 30 channel Indonesia bawaan.
- Pembaruan otomatis dari playlist iptv-org dan dhanytv.
- URL cadangan dengan fallback otomatis.
- Favorit lokal.
- UI D-pad untuk Android TV.
- Layar pengaturan dan refresh manual.
