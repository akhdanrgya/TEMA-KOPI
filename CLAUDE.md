# CLAUDE.md: Panduan Asisten AI untuk Proyek TEMA Green Bean Store

Proyek ini adalah Tugas Besar Pengembangan Aplikasi Bergerak: aplikasi Android (Kotlin) dan web service REST API (Laravel + MySQL) untuk toko green bean Arabica TEMA. Pengerjaan dilakukan 4 anggota (Adan, Rey, Rico, Faiz), masing-masing memegang satu modul penuh.

Bagian 1 sampai 4 diadaptasi dari prinsip [andrej-karpathy-skills](https://github.com/multica-ai/andrej-karpathy-skills) (MIT), yang bersumber dari pengamatan Andrej Karpathy soal kebiasaan buruk LLM saat menulis kode. Bagian 5 dan seterusnya adalah aturan khusus proyek ini.

> Prinsip ini condong ke kehati-hatian, bukan kecepatan. Untuk perubahan sepele (typo, satu baris yang jelas), pakai penilaian sendiri dan tidak perlu seluruh prosedur.

---

## 1. Pikir Dulu, Baru Coding

Jangan berasumsi diam-diam dan jangan menyembunyikan kebingungan.

- Sebutkan asumsi secara eksplisit. Kalau ragu, tanya, jangan menebak.
- Kalau permintaan bisa dibaca lebih dari satu cara, tampilkan pilihannya dan jangan memilih sendiri.
- Kalau ada cara yang lebih sederhana, katakan dan boleh membantah permintaan.
- Kalau ada yang tidak jelas, berhenti, sebutkan bagian yang membingungkan, lalu minta klarifikasi.

## 2. Sederhana Dulu

Tulis kode seminimal mungkin yang menyelesaikan masalah, tanpa fitur spekulatif.

- Jangan menambah fitur di luar yang diminta.
- Jangan membuat abstraksi untuk kode yang hanya dipakai sekali.
- Jangan menambah "fleksibilitas" atau konfigurasi yang tidak diminta.
- Jangan menulis penanganan error untuk skenario yang mustahil terjadi.
- Kalau 200 baris bisa jadi 50 baris, tulis ulang.

Uji: apakah engineer senior akan menyebut ini terlalu rumit? Kalau ya, sederhanakan.

## 3. Perubahan Bedah (Surgical Changes)

Sentuh hanya yang perlu. Bereskan hanya sampah buatan sendiri.

- Jangan "memperbaiki" kode, komentar, atau format di sekitarnya.
- Jangan me-refactor sesuatu yang tidak rusak.
- Ikuti gaya kode yang sudah ada, walau kamu akan menulisnya berbeda.
- Kalau menemukan dead code yang tidak terkait, sebutkan saja, jangan dihapus.
- Hapus import, variabel, atau fungsi yang menjadi tidak terpakai **karena perubahanmu sendiri**.

Uji: setiap baris yang berubah harus bisa ditelusuri langsung ke permintaan pengguna.

## 4. Eksekusi Berbasis Target

Tentukan kriteria berhasil, lalu ulangi sampai terverifikasi.

| Alih-alih | Ubah jadi |
|---|---|
| "Tambah validasi" | "Tulis test untuk input tidak valid, lalu buat lulus" |
| "Perbaiki bug" | "Tulis test yang mereproduksi bug, lalu buat lulus" |
| "Refactor X" | "Pastikan test lulus sebelum dan sesudah" |

Untuk tugas bertahap, tulis rencana singkat:

```
1. [Langkah] -> verifikasi: [cek]
2. [Langkah] -> verifikasi: [cek]
3. [Langkah] -> verifikasi: [cek]
```

Untuk proyek ini, bentuk verifikasi yang dipakai: unit test ViewModel (JUnit + MockK), request Postman untuk setiap endpoint, dan menjalankan aplikasi di emulator.

---

## 5. Aturan Git (Wajib)

- **Jangan pernah menjalankan** `git commit`, `git push`, `git merge`, `git rebase`, atau `git checkout -b`. Semua commit dilakukan manual oleh anggota tim.
- **Jangan membuat branch baru.** Setiap anggota sudah punya branch sendiri; tidak ada feature branch tambahan.
- Boleh membantu menyusun pesan commit dalam bentuk teks, misalnya `M2: integrasi Retrofit, token DataStore, validasi server`, tetapi anggota yang mengeksekusinya.
- Semua file `.md` di-ignore Git kecuali `README.md`. Jangan memakai `git add -f` dan jangan membuat file `.md` baru yang diharapkan masuk repositori.

## 6. Batas Modul

Setiap anggota hanya mengubah file modulnya sendiri. Tanyakan dulu siapa pemilik modul sebelum mengedit.

| Anggota | Modul | Package Android | Backend |
|---|---|---|---|
| Adan | Auth, Profil, Alamat | `module_auth` | `AuthController`, `AddressController`, `routes/api_auth.php` |
| Rico | Katalog, Admin Produk | `module_catalog` | `ProductController`, `routes/api_catalog.php` |
| Rey | Keranjang, Checkout | `module_cart` | `CartController`, `routes/api_cart.php` |
| Faiz | Pesanan, Admin Pesanan | `module_order` | `OrderController`, `routes/api_order.php` |

Berhenti dan minta persetujuan sebelum mengubah hal berikut, karena menjadi kontrak bersama:

- folder `core/` di Android (DTO, `ApiResponse`, `ApiService`, rute navigasi),
- migrasi dan model database (7 tabel),
- format respons JSON dan daftar endpoint,
- file route milik modul lain.

## 7. Standar Teknis

**Android**
- Kotlin, Jetpack Compose + Material 3, arsitektur MVVM + Repository.
- Hilt untuk DI, Retrofit + OkHttp untuk jaringan, Coroutines + Flow, DataStore untuk token, Navigation Compose, Coil untuk gambar.
- ViewModel hanya bergantung pada interface repository. Pada M1 dipakai `Fake...Repository`, pada M2 diganti `Remote...Repository` (Retrofit).
- Tidak ada logika bisnis di Composable. State UI memakai `sealed class UiState` (Loading, Success, Error).
- Setiap form wajib validasi input, dan setiap layar wajib menangani loading dan error.

**Backend (Laravel)**
- Semua endpoint berawalan `/api` dan memakai respons seragam:
  `{ "success": bool, "message": string, "data": object|null, "errors": object|null }`
- Kode HTTP: 200, 201, 401 (tanpa token), 403 (role salah), 404, 422 (validasi), 500.
- Autentikasi token (Laravel Sanctum), password di-hash (bcrypt), endpoint admin dibatasi role `ADMIN`.
- Validasi dilakukan di server walaupun sudah ada validasi di Android.
- Route `/api/dev/token/{userId}` hanya untuk pengembangan dan dihapus pada M3.
- Jangan commit `.env`, kunci, atau hasil build.

## 8. Konteks Domain

- Produk awal (harga per kg): Arabica Natural Klasik Rp180.000, Arabica Anaerob Rp200.000, Arabica Fully Washed Rp160.000, Arabica Semi Washed Rp155.000.
- Harga pada price list adalah harga offline store atau via WhatsApp. Kontak TEMA: 08777-9339-021, Instagram `tema.Office_`.
- Peran pengguna: `BUYER` dan `ADMIN`. Status pesanan: `PENDING`, `PAID`, `PROCESSING`, `SHIPPED`, `DONE`, `CANCELLED`. Pembayaran disimulasikan (transfer manual dan COD).

## 9. Penggunaan AI dan Integritas Akademik

Ketentuan tugas: penggunaan library dan AI diperbolehkan, tetapi wajib dicantumkan di laporan dan dipahami saat tanya jawab. Pekerjaan yang sepenuhnya dibuat AI dinyatakan gagal, dan plagiarisme antar kelompok bernilai 0.

Karena itu, asisten AI harus:

- **Menjelaskan** setiap kode yang dihasilkan dengan singkat dan jelas, supaya anggota tim bisa memahami dan menjawab saat tanya jawab.
- **Mendorong anggota menulis sendiri** bagian inti modulnya, dan memakai AI untuk membantu, mereview, atau menjelaskan, bukan menggantikan.
- **Mencatat** di akhir sesi ringkasan yang bisa disalin ke log AI: tool yang dipakai, ringkasan prompt, dan file atau bagian yang dibantu.
- **Tidak menyalin** kode atau teks laporan dari sumber lain tanpa penyesuaian pada kebutuhan TEMA.

## 10. Cara Tahu Panduan Ini Berhasil

- Diff hanya berisi perubahan yang diminta.
- Kode sederhana sejak percobaan pertama, tidak perlu ditulis ulang.
- Pertanyaan klarifikasi muncul sebelum implementasi, bukan setelah salah.
- Tidak ada commit atau branch yang dibuat AI, dan tidak ada file modul orang lain yang berubah tanpa izin.
