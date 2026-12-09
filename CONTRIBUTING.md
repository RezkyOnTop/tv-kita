# Panduan kontribusi

Terima kasih sudah mau membantu TV Kita.

## Melaporkan bug

Buka issue baru dan sertakan:

- Perangkat dan versi Android, misalnya `C98, Android 13`.
- Versi aplikasi dari layar Pengaturan.
- Langkah yang membuat masalah muncul.
- Logcat kalau aplikasi crash atau berhenti:

```bash
adb connect <IP_STB>:5555
adb logcat -d > logcat.txt
```

Untuk laporan channel mati, sebutkan nama channel dan waktu kejadian. URL yang berubah bisa ditambahkan ke daftar cadangan.

## Mengirim pull request

1. Fork repo dan buat branch dari `main`.
2. Tulis perubahan sekecil mungkin untuk satu masalah.
3. Jalankan `./gradlew :app:testDebugUnitTest` sebelum membuka PR.
4. Jelaskan apa yang berubah dan cara mengujinya di deskripsi PR.

## Gaya kode

- Kotlin resmi, indentasi 4 spasi.
- Nama kelas dan composable memakai PascalCase, fungsi dan variabel memakai camelCase.
- Tambahkan tes untuk logika di folder `data/`.
- Jangan menambah dependency baru tanpa alasan yang jelas.
- Jangan memasukkan playlist yang butuh akun, DRM, atau kredensial pribadi.

## Ruang lingkup

TV Kita sengaja tetap kecil: channel live, favorit, dan update otomatis. Fitur EPG, VOD, catch-up, unduhan, dan cast berada di luar ruang lingkup.
