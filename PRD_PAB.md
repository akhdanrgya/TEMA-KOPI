# Product Requirements Document (PRD)

## Rancang Bangun Aplikasi Mobile E-Commerce Green Bean Arabica "TEMA" Berbasis Kotlin (Android Studio) dan Web Service REST API

**Disusun oleh:** Kelompok 4 anggota (Adan, Rey, Rico, Faiz), Mata Kuliah Pengembangan Aplikasi Bergerak, Program Studi Sistem Informasi, Telkom University **Versi:** 1.1 (disesuaikan dengan ketentuan Tugas Besar 2026) **Status:** Draft untuk disepakati tim

---

## 1. Ringkasan Produk

Produk ini terdiri atas dua bagian yang saling terhubung: aplikasi Android (Kotlin) dan web service REST API buatan sendiri dengan basis data MySQL. Aplikasi digunakan untuk menjual biji kopi mentah (*green bean*) Arabica milik TEMA: pembeli melihat katalog, memesan dalam satuan kilogram, melakukan checkout, dan memantau status pesanan, sedangkan admin mengelola produk serta memperbarui status pesanan.

Data produk awal mengacu pada price list TEMA:

| Produk | Harga/Kg |
| --- | --- |
| Arabica Natural Klasik | Rp180.000 |
| Arabica Anaerob | Rp200.000 |
| Arabica Fully Washed | Rp160.000 |
| Arabica Semi Washed | Rp155.000 |

**Catatan bisnis dari price list:** harga di atas merupakan harga *offline store*/via WhatsApp. Kontak pemesanan: 08777-9339-021 dan Instagram tema.Office\_. Aplikasi menyediakan tombol "Hubungi via WhatsApp" sebagai jalur alternatif pemesanan.

> **Catatan penting:** Tugas Besar mewajibkan UMKM yang benar-benar ada dan kebutuhan digali langsung dari pemiliknya. Daftar fitur pada PRD ini masih draf awal, sehingga harus divalidasi lewat wawancara dengan pemilik TEMA dan hasilnya dicantumkan di laporan. Nama "TEMA Green Bean Store" adalah asumsi tim.

## 2. Tujuan dan Metrik Keberhasilan

**Tujuan**

1. Menghasilkan aplikasi Android (Kotlin) utuh yang terhubung ke web service REST API buatan sendiri, dengan alur lengkap: registrasi, katalog, keranjang, checkout, riwayat pesanan.
2. Memenuhi seluruh spesifikasi wajib Tugas Besar (Bagian 5.1): minimal 12 endpoint, minimal 4 tabel berelasi, autentikasi token, dan 2 peran pengguna.
3. Menerapkan arsitektur MVVM dan penggunaan Git yang rapi, karena keduanya dinilai (15%).
4. Menerapkan pembagian kerja full-stack per modul sehingga setiap anggota dapat bekerja asinkron.
5. Menyiapkan laporan, presentasi, dan paket program siap kumpul pada Minggu ke-16.

**Metrik keberhasilan**

- 100% fitur *Must Have* berfungsi saat demo, termasuk pertukaran data aplikasi dengan API.
- Minimal 12 endpoint (target 26) berfungsi dan terdokumentasi di Postman.
- Setiap anggota menyelesaikan 3 milestone modulnya, dengan riwayat commit pada branch masing-masing.
- Aplikasi berjalan tanpa *crash* pada alur utama di emulator dan minimal satu HP fisik.
- Setiap anggota mampu menjelaskan seluruh kode modulnya saat tanya jawab.

## 3. Target Pengguna

| Persona | Deskripsi | Kebutuhan Utama |
| --- | --- | --- |
| Pembeli | Pelaku usaha kafe, roaster rumahan, atau penikmat kopi | Melihat jenis biji, harga per kg, memesan dengan mudah |
| Admin (pemilik TEMA) | Pengelola toko | Mengelola produk, stok, dan status pesanan |

## 4. Ruang Lingkup

**Dalam ruang lingkup:** analisis kebutuhan, perancangan (use case, ERD, mockup, daftar API), aplikasi Android, web service REST API dengan MySQL, pengujian, laporan, dan presentasi. Cakupan berakhir ketika aplikasi berhasil bertukar data dengan web service.

**Di luar ruang lingkup:** publikasi ke Play Store, deployment ke server produksi, payment gateway nyata, integrasi kurir real-time, dan chat internal. Aplikasi dijalankan di emulator atau HP dengan server lokal, dan pembayaran disimulasikan (transfer manual dan COD).

## 5. Spesifikasi Teknis

| Komponen | Pilihan |
| --- | --- |
| Bahasa Android | Kotlin |
| IDE | Android Studio |
| UI | Jetpack Compose + Material 3 |
| Arsitektur Android | MVVM + Repository Pattern |
| Networking | Retrofit + OkHttp (interceptor token) + Gson |
| Dependency Injection | Hilt |
| Asinkron | Kotlin Coroutines + Flow |
| Penyimpanan token | DataStore |
| Navigasi | Navigation Compose |
| Gambar | Coil (menampilkan), multipart upload (mengunggah) |
| Web service | Laravel (PHP) + Laravel Sanctum untuk token (framework bebas; tim boleh memakai Express.js jika lebih nyaman) |
| Basis data | MySQL (XAMPP atau Laragon) |
| Keamanan | Hash password bcrypt, endpoint dilindungi token, validasi di server |
| Dokumentasi API | Postman Collection (diekspor ke repositori) |
| Pengujian | JUnit + MockK (ViewModel), Postman (API) |
| Minimum SDK | API 26 (Android 8.0) |

### 5.1 Kesesuaian dengan Ketentuan Tugas Besar

| Ketentuan | Cara PRD memenuhi | Penanggung jawab |
| --- | --- | --- |
| Login/registrasi dan logout | AUTH-01 dan AUTH-02 | Adan |
| Minimal 6 screen | Lebih dari 12 screen: login, register, profil, alamat, katalog, detail, keranjang, checkout, riwayat, detail pesanan, admin produk, admin pesanan | Semua |
| CRUD minimal 2 entitas lewat API | Produk, alamat, dan keranjang (CRUD penuh) | Rico, Adan, Rey |
| Daftar data dengan pencarian | Katalog dengan pencarian dan filter (CAT-02, CAT-03) | Rico |
| Unggah gambar | Gambar produk (CAT-05) dan bukti pembayaran (ORD-04) | Rico, Faiz |
| Validasi input, loading, dan error | Validasi di semua form; `UiState` Loading, Success, Error di setiap ViewModel | Semua |
| Minimal 2 peran pengguna | BUYER dan ADMIN | Adan |
| Minimal 4 tabel berelasi | 7 tabel (Bagian 7.1) | Semua |
| Minimal 12 endpoint (GET, POST, PUT, DELETE) | 26 endpoint (Bagian 7.2) | Semua |
| Endpoint terproteksi token, password di-hash | Sanctum + bcrypt | Adan |
| Respons JSON seragam | Format di Bagian 7.4 | Semua |
| Dokumentasi API | Postman Collection per modul, digabung di M3 | Semua |
| MVVM dan Git | Bagian 6 dan 13 | Semua |
| UMKM nyata, kebutuhan dari pemilik | Wawancara pemilik TEMA, hasil masuk laporan | Semua |
| Penggunaan AI dicantumkan | Log AI (Bagian 18) | Semua |

## 6. Prinsip Kerja Asinkron (Aturan Wajib Tim)

Agar tidak ada anggota yang menunggu anggota lain, tim menyepakati prinsip berikut. Karena setiap modul mencakup Android dan web service, setiap anggota bekerja full-stack pada modulnya.

1. **Skeleton sekali di awal.** Pada kickoff (bersama, satu kali), tim membuat proyek Android dan proyek Laravel dasar yang sudah berisi migrasi 7 tabel, model, seeder data TEMA, middleware token, dan struktur folder. Setelah itu tidak ada pekerjaan bersama sampai integrasi.
2. **Contract-first.** Skema database, kontrak API, format respons JSON, dan rute navigasi didefinisikan pada Bagian 7. Setiap anggota membangun terhadap kontrak tersebut, bukan terhadap kode anggota lain.
3. **Fake repository dan seeder.** Di Android, setiap anggota membuat implementasi *fake* untuk repository modul lain. Di backend, seeder menyediakan user, produk, dan alamat contoh, serta route sementara `/api/dev/token/{userId}` agar token bisa didapat tanpa menunggu modul Auth (route ini dihapus pada M3).
4. **Satu modul, satu folder.** Anggota hanya mengubah controller, file route, dan package Android milik modulnya. Perubahan skema atau kontrak harus disetujui semua anggota.
5. **Server lokal masing-masing.** Setiap anggota menjalankan backend dan MySQL di laptop sendiri (emulator memakai `http://10.0.2.2:8000`). Migrasi dan seeder ada di repositori sehingga isi database identik.
6. **Integrasi di akhir.** Mengganti *fake* menjadi implementasi Retrofit asli dilakukan pada Milestone 3 lewat binding Hilt.
7. **Branch dan commit.** Setiap anggota bekerja pada branch miliknya sendiri dan melakukan commit secara manual. Tidak ada *feature branch* tambahan.

### Struktur Repositori

```
repo/
├── README.md            // satu-satunya file .md yang masuk Git
├── CLAUDE.md            // panduan asisten AI, lokal (di-ignore Git)
├── .gitignore
├── android/app/src/main/java/com/tema/store/
│   ├── core/            // kontrak bersama: DTO, ApiResponse, ApiService, rute
│   ├── module_auth/     // Adan
│   ├── module_catalog/  // Rico
│   ├── module_cart/     // Rey
│   ├── module_order/    // Faiz
│   └── app/             // MainActivity, NavHost (digabung di M3)
├── backend/
│   ├── database/        // migrasi dan seeder (dari skeleton)
│   ├── app/Http/Controllers/  // AuthController, AddressController (Adan)
│   │                          // ProductController (Rico), CartController (Rey)
│   │                          // OrderController (Faiz)
│   └── routes/          // api_auth.php, api_catalog.php, api_cart.php, api_order.php
├── docs/                // Postman collection, ERD, mockup, draf laporan (non-.md)
└── tema_store.sql       // ekspor database final
```

## 7. Kontrak Bersama (Shared Contract)

Bagian ini adalah satu-satunya titik kesepakatan antar anggota: skema database, kontrak API, format respons, dan rute navigasi. Perubahan hanya boleh dilakukan jika disetujui seluruh anggota.

### 7.1 Skema Database (MySQL)

| Tabel | Kolom utama | Relasi | Pemilik |
| --- | --- | --- | --- |
| users | id, name, email (unik), phone, password (hash), role (BUYER/ADMIN), created\_at | - | Adan |
| addresses | id, user\_id, recipient, phone, full\_address, city, postal\_code | user\_id mengacu ke users.id | Adan |
| categories | id, name (Natural, Anaerob, Fully Washed, Semi Washed) | - | Rico |
| products | id, category\_id, name, price\_per\_kg, stock\_kg, description, image\_path | category\_id mengacu ke categories.id | Rico |
| cart\_items | id, user\_id, product\_id, quantity\_kg | user\_id mengacu ke users.id; product\_id mengacu ke products.id | Rey |
| orders | id, user\_id, address\_id, payment\_method (TRANSFER/COD), total\_price, status (PENDING/PAID/PROCESSING/SHIPPED/DONE/CANCELLED), notes, payment\_proof\_path, created\_at | user\_id mengacu ke users.id; address\_id mengacu ke addresses.id | Faiz |
| order\_items | id, order\_id, product\_id, product\_name, price\_per\_kg, quantity\_kg | order\_id mengacu ke orders.id; product\_id mengacu ke products.id | Faiz |

Relasi utama: users 1-N addresses, categories 1-N products, users 1-N cart\_items, users 1-N orders, orders 1-N order\_items. Gambar ERD untuk laporan dibuat dari tabel ini.

### 7.2 Kontrak REST API

Seluruh endpoint berawalan `/api`. Akses "Token" berarti header `Authorization: Bearer <token>` wajib ada; "Admin" berarti token dengan role ADMIN.

| No | Method | Endpoint | Akses | Fungsi | Pemilik |
| --- | --- | --- | --- | --- | --- |
| 1 | POST | /register | Publik | Registrasi pengguna | Adan |
| 2 | POST | /login | Publik | Login, mengembalikan token | Adan |
| 3 | POST | /logout | Token | Logout, token dicabut | Adan |
| 4 | GET | /profile | Token | Lihat profil | Adan |
| 5 | PUT | /profile | Token | Ubah profil | Adan |
| 6 | GET | /addresses | Token | Daftar alamat milik pengguna | Adan |
| 7 | POST | /addresses | Token | Tambah alamat | Adan |
| 8 | PUT | /addresses/{id} | Token | Ubah alamat | Adan |
| 9 | DELETE | /addresses/{id} | Token | Hapus alamat | Adan |
| 10 | GET | /categories | Token | Daftar jenis proses | Rico |
| 11 | GET | /products?search=&category\_id= | Token | Daftar produk dengan pencarian dan filter | Rico |
| 12 | GET | /products/{id} | Token | Detail produk | Rico |
| 13 | POST | /products | Admin | Tambah produk (multipart, unggah gambar) | Rico |
| 14 | PUT | /products/{id} | Admin | Ubah produk dan stok | Rico |
| 15 | DELETE | /products/{id} | Admin | Hapus produk | Rico |
| 16 | GET | /cart | Token | Isi keranjang | Rey |
| 17 | POST | /cart | Token | Tambah item ke keranjang | Rey |
| 18 | PUT | /cart/{product\_id} | Token | Ubah jumlah (kg) | Rey |
| 19 | DELETE | /cart/{product\_id} | Token | Hapus item | Rey |
| 20 | POST | /checkout | Token | Buat pesanan dari keranjang, kurangi stok, kosongkan keranjang | Rey |
| 21 | GET | /orders | Token | Riwayat pesanan pengguna | Faiz |
| 22 | GET | /orders/{id} | Token | Detail pesanan | Faiz |
| 23 | PUT | /orders/{id}/cancel | Token | Batalkan pesanan berstatus PENDING | Faiz |
| 24 | POST | /orders/{id}/payment-proof | Token | Unggah bukti pembayaran (multipart) | Faiz |
| 25 | GET | /admin/orders?status= | Admin | Semua pesanan, filter status | Faiz |
| 26 | PUT | /admin/orders/{id}/status | Admin | Ubah status pesanan | Faiz |

### 7.3 Rute Navigasi

| Rute | Pemilik | Keterangan |
| --- | --- | --- |
| `login`, `register`, `profile`, `address_list`, `address_form` | Anggota 1 | Autentikasi dan profil |
| `catalog`, `product_detail/{productId}`, `admin_product_list`, `admin_product_form` | Anggota 2 | Katalog dan manajemen produk |
| `cart`, `checkout`, `order_success/{orderId}` | Anggota 3 | Keranjang dan checkout |
| `order_history`, `order_detail/{orderId}`, `admin_order_list` | Anggota 4 | Pesanan dan pelacakan |

Setiap modul menyediakan satu fungsi ekstensi `NavGraphBuilder.xxxGraph(navController)` agar mudah digabung.

### 7.4 Format Respons JSON Seragam

Semua endpoint memakai bentuk yang sama. Kode HTTP yang dipakai: 200, 201, 401 (tanpa token), 403 (role salah), 404, 422 (validasi), 500.

```json
// Sukses
{ "success": true, "message": "Produk berhasil dimuat", "data": { }, "errors": null }

// Gagal validasi (HTTP 422)
{ "success": false, "message": "Validasi gagal", "data": null, "errors": { "email": ["Format email tidak valid"] } }
```

### 7.5 Repository di Android

Setiap modul memiliki interface repository (misalnya `ProductRepository`) dengan dua implementasi: `Fake...` pada M1 dan `Remote...` berbasis Retrofit pada M2. ViewModel hanya bergantung pada interface, dan state UI memakai `sealed class UiState` (Loading, Success, Error).

## 8. Pembagian Modul dan Peran

Setiap anggota memegang **satu modul penuh** (aplikasi Android dan web service) dan mengerjakannya bertahap dari pondasi hingga finalisasi, sehingga alur kerja sesuai dengan perannya. Pembagian sudah disepakati: Rico memegang Katalog dan Rey memegang Keranjang dan Checkout.

| Anggota | Nama | Peran | Modul | Tabel dan endpoint | Kebutuhan dari modul lain (diganti fake atau seeder) |
| --- | --- | --- | --- | --- | --- |
| 1 | Adan | Authentication & User Engineer | Auth, Profil, Alamat | users, addresses; endpoint 1-9 | Tidak ada |
| 2 | Rico | Catalog & Product Engineer | Katalog, Pencarian, Detail, Admin Produk, unggah gambar | categories, products; endpoint 10-15 | Token dan role dari seeder atau route dev |
| 3 | Rey | Cart & Checkout Engineer | Keranjang, Checkout | cart\_items; endpoint 16-20 (checkout juga menulis orders dan order\_items) | users, addresses, products dari seeder |
| 4 | Faiz | Order & Admin Engineer | Riwayat, Detail, Status, Admin Pesanan, bukti bayar, kontak WA | orders, order\_items; endpoint 21-26 | Data pesanan dummy dari seeder |

## 9. Kebutuhan Fungsional per Modul

Prioritas: **M** = Must Have, **S** = Should Have, **C** = Could Have.

### Modul 1: Authentication & User (Anggota 1: Adan)

| ID | Kebutuhan | Prioritas |
| --- | --- | --- |
| AUTH-01 | Registrasi dengan nama, email, nomor HP, password | M |
| AUTH-02 | Login dan logout berbasis token (Bearer), token tersimpan di DataStore | M |
| AUTH-03 | Validasi input (format email, panjang password, field kosong) | M |
| AUTH-04 | Lihat dan edit profil | M |
| AUTH-05 | CRUD alamat pengiriman | M |
| AUTH-06 | Reset password via email | S |
| AUTH-07 | Penentuan role BUYER atau ADMIN | M |

### Modul 2: Catalog & Product (Anggota 2: Rico)

| ID | Kebutuhan | Prioritas |
| --- | --- | --- |
| CAT-01 | Daftar produk (Natural Klasik, Anaerob, Fully Washed, Semi Washed) dengan harga per kg | M |
| CAT-02 | Pencarian berdasarkan nama | M |
| CAT-03 | Filter berdasarkan jenis proses | M |
| CAT-04 | Halaman detail produk dan tombol tambah ke keranjang | M |
| CAT-05 | Admin: tambah, ubah, hapus produk dan stok, termasuk unggah gambar produk | M |
| CAT-06 | Tampilan loading, kosong, dan error | S |
| CAT-07 | Urutkan berdasarkan harga | C |

### Modul 3: Cart & Checkout (Anggota 3: Rey)

| ID | Kebutuhan | Prioritas |
| --- | --- | --- |
| CRT-01 | Tambah, ubah jumlah (kg), dan hapus item keranjang | M |
| CRT-02 | Hitung subtotal dan total otomatis | M |
| CRT-03 | Keranjang tersimpan di server (tabel cart\_items) lewat API dan tetap ada saat login ulang | S |
| CRT-04 | Checkout: pilih alamat, metode pembayaran (Transfer Manual atau COD), ringkasan | M |
| CRT-05 | Validasi stok dan jumlah minimum sebelum checkout | M |
| CRT-06 | Halaman sukses pesanan | M |
| CRT-07 | Catatan pesanan opsional | C |

### Modul 4: Order & Admin (Anggota 4: Faiz)

| ID | Kebutuhan | Prioritas |
| --- | --- | --- |
| ORD-01 | Riwayat pesanan pengguna | M |
| ORD-02 | Detail pesanan dan linimasa status | M |
| ORD-03 | Admin: daftar semua pesanan, filter status, dan ubah status | M |
| ORD-04 | Unggah bukti pembayaran transfer (gambar) | M |
| ORD-05 | Tombol Hubungi via WhatsApp (08777-9339-021) dan tautan Instagram | M |
| ORD-06 | Batalkan pesanan berstatus PENDING | S |
| ORD-07 | Notifikasi lokal saat status berubah | C |

## 10. Kebutuhan Non-Fungsional

- **Kinerja:** respons API kurang dari 2 detik di jaringan lokal; halaman utama termuat kurang dari 3 detik.
- **Keamanan:** password di-hash (bcrypt), semua endpoint selain register dan login dilindungi token, endpoint admin dibatasi role, validasi input di Android dan di server, file `.env` tidak di-commit.
- **Konsistensi API:** seluruh respons memakai format JSON seragam (Bagian 7.4).
- **Usability:** mengikuti Material Design 3, mendukung mode gelap, state loading dan error jelas.
- **Kompatibilitas:** Android 8.0 (API 26) ke atas.
- **Kualitas kode:** konvensi Kotlin, tanpa logika bisnis di Composable, minimal satu unit test ViewModel per modul.

## 11. Rencana Milestone (3 Tahap per Anggota)

Setiap anggota memiliki **3 milestone yang sama pola tahapannya**, namun isinya sesuai modul masing-masing. Hari pengerjaan ditentukan sendiri oleh tiap anggota (lihat Bagian 12).

### Pola Umum

| Milestone | Fokus | Android | Web service |
| --- | --- | --- | --- |
| M1 | Pondasi | Struktur package, UI layar modul, fake repository | Controller dan route modul, endpoint dasar berjalan di Postman dengan data seeder |
| M2 | Logika dan koneksi API | ViewModel, Retrofit ke API sendiri, validasi, state loading dan error | Validasi server, token dan role, unggah file (jika ada), Postman collection modul |
| M3 | Integrasi dan finalisasi | Ganti fake ke Remote, uji lintas modul, unit test, perbaikan bug | Hapus route dev token, uji ulang semua endpoint, dokumentasi API final, bagian laporan modul |

### Anggota 1 (Adan): Authentication & User

| Milestone | Tugas Android | Tugas web service | Definition of Done |
| --- | --- | --- | --- |
| M1 | Setup `module_auth`; UI Login, Register, Profil, Daftar dan Form Alamat; `FakeAuthRepository` | `AuthController` dan `AddressController`; endpoint register, login, logout (password bcrypt) di Postman | Layar tampil dan navigasi berjalan; register dan login berhasil lewat Postman |
| M2 | `AuthViewModel`, Retrofit, token di DataStore, interceptor Authorization, validasi input, CRUD alamat | Validasi server (422), endpoint profile dan addresses (GET, POST, PUT, DELETE), role BUYER/ADMIN, Postman collection Auth | Registrasi, login, logout, edit profil, dan CRUD alamat berfungsi dari aplikasi ke API lokal |
| M3 | `authGraph()`, proteksi navigasi berdasarkan role, unit test, perbaikan bug | Hapus route dev token, uji ulang 9 endpoint, dokumentasi API Auth | Modul siap digabung; bagian laporan ERD dan implementasi Auth selesai |

### Anggota 2 (Rico): Catalog & Product

| Milestone | Tugas Android | Tugas web service | Definition of Done |
| --- | --- | --- | --- |
| M1 | Setup `module_catalog`; UI daftar produk, kartu produk, detail; `FakeProductRepository` berisi 4 produk TEMA | `ProductController`; endpoint GET categories, GET products, GET detail; seeder 4 produk TEMA | Katalog dan detail tampil; GET produk berhasil lewat Postman |
| M2 | `CatalogViewModel`, Retrofit, pencarian dan filter kategori, UI admin produk dengan pemilih gambar dan unggah multipart | POST, PUT, DELETE produk (admin), penyimpanan gambar di storage lokal, query search dan filter, Postman collection Katalog | Pencarian, filter, dan CRUD admin termasuk unggah gambar berfungsi |
| M3 | `catalogGraph()`, proteksi halaman admin, state kosong dan error, unit test | Uji role admin dan buyer (403), dokumentasi API Katalog | Modul siap digabung; bagian laporan use case dan implementasi Katalog selesai |

### Anggota 3 (Rey): Cart & Checkout

| Milestone | Tugas Android | Tugas web service | Definition of Done |
| --- | --- | --- | --- |
| M1 | Setup `module_cart`; UI keranjang, checkout, sukses; `FakeCartRepository` serta fake auth dan product | `CartController`; endpoint GET dan POST cart memakai token dari route dev | Alur keranjang ke checkout tampil; endpoint cart berjalan di Postman |
| M2 | `CartViewModel`, `CheckoutViewModel`, Retrofit, total otomatis, validasi stok dan jumlah | PUT dan DELETE cart; POST checkout dalam satu transaksi database (buat orders dan order\_items, kurangi stok, kosongkan keranjang) | Checkout menghasilkan pesanan valid di database |
| M3 | `cartGraph()`, hubungkan ke alamat dan produk asli, uji alur lengkap, unit test | Uji transaksi checkout (stok kurang, keranjang kosong), dokumentasi API Cart | Modul siap digabung; bagian laporan analisis kebutuhan, mockup, dan pengujian checkout selesai |

### Anggota 4 (Faiz): Order & Admin

| Milestone | Tugas Android | Tugas web service | Definition of Done |
| --- | --- | --- | --- |
| M1 | Setup `module_order`; UI riwayat, detail, linimasa status, admin pesanan; `FakeOrderRepository`; tombol WhatsApp dan Instagram | `OrderController`; endpoint GET orders dan detail; seeder pesanan contoh | Layar tampil dengan pesanan dummy; tombol WA terbuka; GET orders berhasil di Postman |
| M2 | `OrderViewModel`, Retrofit, filter status, aksi admin ubah status, batalkan pesanan, unggah bukti bayar (pemilih gambar, multipart) | Cancel, payment-proof upload, admin orders, update status dengan validasi transisi status, Postman collection Order | Admin mengubah status dan pembeli melihat perubahannya; unggah bukti bayar berfungsi |
| M3 | `orderGraph()`, notifikasi lokal (opsional), unit test, penggabungan akhir NavHost, build APK | Uji end-to-end seluruh endpoint, gabungkan Postman collection, ekspor `tema_store.sql` | Seluruh modul tergabung; demo end-to-end berjalan; APK dan SQL siap |

> **Catatan:** penggabungan akhir `NavHost` pada M3 Faiz cukup memanggil keempat fungsi `xxxGraph()` dan mengganti binding Hilt dari fake ke Remote. Di sisi backend tidak ada penggabungan kode karena route tiap modul sudah terpisah dan skema berasal dari skeleton; yang diperlukan hanya pengujian lintas modul.

## 12. Jadwal Pengerjaan (Diisi oleh Masing-Masing Anggota)

Setiap anggota menentukan sendiri hari pengerjaan tiap milestone. Isi tabel berikut saat kickoff, lalu simpan di repositori.

| Anggota | Milestone | Hari/Tanggal Pengerjaan | Estimasi Durasi | Status |
| --- | --- | --- | --- | --- |
| Adan | M1 | \_\_\_\_ | \_\_\_ hari | Belum |
| Adan | M2 | \_\_\_\_ | \_\_\_ hari | Belum |
| Adan | M3 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rey | M1 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rey | M2 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rey | M3 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rico | M1 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rico | M2 | \_\_\_\_ | \_\_\_ hari | Belum |
| Rico | M3 | \_\_\_\_ | \_\_\_ hari | Belum |
| Faiz | M1 | \_\_\_\_ | \_\_\_ hari | Belum |
| Faiz | M2 | \_\_\_\_ | \_\_\_ hari | Belum |
| Faiz | M3 | \_\_\_\_ | \_\_\_ hari | Belum |

**Aturan penjadwalan**

- Urutan M1, M2, M3 pada tiap anggota tidak boleh dibalik.
- Antar anggota tidak ada ketergantungan jadwal untuk M1 dan M2.
- Disarankan seluruh M3 selesai paling lambat satu minggu sebelum pengumpulan di Minggu ke-16 agar ada waktu uji bersama, penyusunan laporan, dan latihan presentasi.
- Jika anggota terlambat, anggota lain tetap berjalan; hanya penggabungan akhir yang menunggu.

## 13. Alur Version Control

1. Setiap anggota bekerja pada **branch miliknya sendiri** yang dibuat oleh anggota tersebut. Tidak ada *feature branch* tambahan.
2. **Commit dilakukan secara manual** oleh masing-masing anggota; tidak ada *auto-commit*.
3. Disarankan minimal satu commit per milestone dengan pesan yang jelas, misalnya:
   - `M1: UI login dan register dengan fake repository, endpoint register dan login`
   - `M2: integrasi Retrofit, token DataStore, validasi server`
   - `M3: finalisasi modul auth, unit test, dokumentasi API`
4. Anggota hanya mengubah folder dan file modulnya. Perubahan pada `core/`, migrasi, atau kontrak API harus disetujui bersama.
5. File `.env`, kunci, dan hasil build tidak di-commit (diatur lewat `.gitignore` dari skeleton).
6. Riwayat commit tiap anggota menjadi bukti kontribusi dan bagian dari penilaian Git, sehingga pekerjaan dicommit bertahap, bukan satu commit besar di akhir.
7. Penggabungan antar branch dilakukan bersama pada tahap finalisasi.

**Aturan file Markdown.** Semua file `.md` di-ignore Git kecuali `README.md`, sehingga `CLAUDE.md` bersifat lokal. Setiap anggota menyalin `CLAUDE.md` dari grup tim ke root repositori di laptop masing-masing, dan tidak ada yang melakukan `git add -f` pada file `.md` lain.

## 14. Alur Pengguna Utama

**Pembeli:** Register/Login, lihat katalog, buka detail produk, tambah ke keranjang, atur jumlah kg, checkout (pilih alamat dan pembayaran), pesanan dibuat, pantau di riwayat pesanan.

**Admin:** Login sebagai admin, kelola produk dan stok, lihat semua pesanan, ubah status pesanan.

## 15. Risiko dan Mitigasi

| Risiko | Dampak | Mitigasi |
| --- | --- | --- |
| Perubahan skema atau kontrak sepihak | Android dan API tidak cocok | Perubahan wajib disetujui semua; Postman collection menjadi acuan |
| Anggota terlambat | Integrasi tertunda | Modul berjalan mandiri dengan fake dan seeder; M3 diberi cadangan waktu |
| Konflik saat penggabungan | Waktu terbuang | Satu modul satu folder; file route terpisah; commit rutin |
| HP atau emulator tidak bisa terhubung ke server lokal | Demo gagal | Emulator memakai 10.0.2.2; HP dan laptop satu Wi-Fi; uji koneksi sejak M2 |
| Penggunaan AI berlebihan | Dinilai full AI (gagal) dan tidak bisa menjawab tanya jawab | AI hanya sebagai bantuan; catat di log AI; setiap anggota wajib paham kode modulnya |
| Kemiripan dengan kelompok lain | Nilai 0 | Fitur dan data berdasarkan wawancara TEMA sendiri; laporan ditulis dengan kata-kata sendiri |
| Pemilik UMKM sulit ditemui | Analisis kebutuhan lemah | Jadwalkan wawancara sejak minggu pertama; simpan bukti (catatan, foto, chat) |
| Ruang lingkup membengkak | Tidak selesai | Fokus pada Must Have; Could Have hanya jika waktu cukup |

## 16. Rencana Pengujian

- **Unit test:** minimal satu ViewModel utama per modul (JUnit + MockK).
- **Uji API:** setiap endpoint diuji di Postman untuk kasus sukses, validasi gagal (422), tanpa token (401), dan role salah (403); hasilnya menjadi bukti di laporan.
- **Uji manual per modul:** dilakukan pemilik modul pada M3.
- **Uji integrasi bersama:** alur Register hingga Riwayat Pesanan dan alur admin setelah penggabungan.
- **Uji perangkat:** emulator dan minimal satu HP fisik.

## 17. Definition of Done Proyek

- Seluruh fitur Must Have berfungsi end-to-end dan aplikasi benar-benar bertukar data dengan web service.
- Seluruh ketentuan pada Bagian 5.1 terpenuhi.
- Setiap anggota menyelesaikan M1, M2, dan M3 dengan commit pada branch masing-masing.
- Paket kumpul lengkap (Bagian 18) dan diberi nama sesuai ketentuan.
- Setiap anggota dapat menjelaskan kode modulnya saat tanya jawab.
- Demo aplikasi berhasil dilakukan.

## 18. Pengumpulan, Penilaian, dan Penggunaan AI

Pengumpulan dilakukan di LMS pada Minggu ke-16 dalam satu ZIP bernama `TUBES_[NamaKelompok]_KELAS`, berisi tiga berkas berikut.

| Berkas | Isi | Penanggung jawab |
| --- | --- | --- |
| Laporan (PDF) | Analisis kebutuhan, perancangan (use case, ERD, mockup, daftar API), implementasi, pengujian, pembagian tugas | Analisis kebutuhan dan mockup: Rey; use case: Rico; ERD dan daftar API: Adan; pengujian, pembagian tugas, dan penyatuan PDF: Faiz; bagian implementasi ditulis pemilik modul |
| Program | Source code Android dan web service, file SQL, APK, dokumentasi API | Faiz (APK dan SQL); setiap anggota merapikan modulnya |
| Presentasi (PPT/PDF) | Maksimal 15 slide, disertai demo aplikasi | Disusun bersama; setiap anggota membawakan modulnya |

| Aspek penilaian | Bobot | Fokus tim |
| --- | --- | --- |
| Fungsionalitas aplikasi Android | 25% | Seluruh modul dan alur lengkap berjalan |
| Web service dan integrasi API | 25% | 26 endpoint, token, hash password, JSON seragam, Postman |
| Kualitas kode dan arsitektur (MVVM, Git) | 15% | MVVM konsisten, commit bertahap per branch |
| Laporan | 15% | Bukti wawancara TEMA, perancangan, dan pengujian lengkap |
| Presentasi dan demo | 15% | Maksimal 15 slide, demo alur utama tanpa kendala |
| Fitur tambahan atau inovasi | 5% | Notifikasi lokal, reset password, urut harga |

**Aturan penggunaan AI dan library.** Penggunaan library dan AI diperbolehkan, tetapi wajib dicantumkan di laporan dan dipahami saat tanya jawab; pekerjaan yang sepenuhnya dibuat AI dinyatakan gagal. Aturan tim: (1) setiap anggota mencatat log AI berisi nama tool, ringkasan prompt, dan bagian yang dibantu; (2) kode dari AI wajib dibaca, diuji, dan disesuaikan dengan kebutuhan TEMA; (3) daftar library dan log AI dimasukkan ke laporan. Plagiarisme kode atau laporan antar kelompok mendapat nilai 0.

**CLAUDE.md.** Panduan perilaku asisten AI untuk proyek ini (prinsip berpikir sebelum coding, solusi sederhana, perubahan bedah, dan eksekusi berbasis target, diadaptasi dari [andrej-karpathy-skills](https://github.com/multica-ai/andrej-karpathy-skills), lisensi MIT) disimpan lokal dan wajib disebut di laporan sebagai bagian dari penggunaan AI.

## 19. Lampiran: Checklist Kickoff

- [ ] Seluruh anggota membaca dan menyetujui Bagian 5.1, 6, dan 7.
- [ ] Wawancara pemilik TEMA dijadwalkan dan hasilnya dicatat (bukti disimpan).
- [ ] Skeleton Android dan Laravel dibuat sekali bersama (migrasi 7 tabel, model, seeder, middleware token, file route per modul, route dev token, .gitignore, CLAUDE.md).
- [ ] MySQL lokal (XAMPP atau Laragon) terpasang di semua laptop; migrasi dan seeder berjalan.
- [ ] Postman collection kosong per modul dibuat di folder docs.
- [ ] Setiap anggota membuat branch masing-masing.
- [ ] Tabel jadwal Bagian 12 sudah diisi.
- [ ] Format log penggunaan AI disepakati dan dibuat.
