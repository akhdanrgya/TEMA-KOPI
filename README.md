# TEMA Green Bean Store

Aplikasi Android (Kotlin + Jetpack Compose) dan REST API (Laravel + MySQL) untuk toko green bean Arabica TEMA. Proyek ini adalah Tugas Besar Pengembangan Aplikasi Bergerak.

| Anggota | Modul                  | Package Android  | Backend                                                      |
| ------- | ---------------------- | ---------------- | ------------------------------------------------------------ |
| Adan    | Auth, Profil, Alamat   | `module_auth`    | `AuthController`, `AddressController`, `routes/api_auth.php` |
| Rico    | Katalog, Admin Produk  | `module_catalog` | `ProductController`, `routes/api_catalog.php`                |
| Rey     | Keranjang, Checkout    | `module_cart`    | `CartController`, `routes/api_cart.php`                      |
| Faiz    | Pesanan, Admin Pesanan | `module_order`   | `OrderController`, `routes/api_order.php`                    |

Setiap anggota hanya mengubah file modulnya sendiri. Kalau perlu mengubah kontrak bersama (folder `core/`, migrasi/model, format respons JSON, daftar endpoint, atau route modul lain), diskusikan dulu di grup.

---

## Struktur Repo

```
MOBILE-APPS/
├── app/                      # Aplikasi Android
│   └── src/
│       ├── main/java/com/tema/store/
│       │   ├── app/          # MainViewModel, TemaRoot (NavHost + bottom bar)
│       │   ├── core/         # KONTRAK BERSAMA, jangan diubah tanpa diskusi
│       │   │   ├── network/  # ApiService, Dto, ApiResponse, SafeApiCall, AuthInterceptor
│       │   │   ├── data/     # SessionStore (DataStore token), CartCounter
│       │   │   ├── di/       # NetworkModule (Retrofit, OkHttp)
│       │   │   ├── navigation/ # Routes (semua nama rute)
│       │   │   ├── ui/       # UiState, theme/, components/
│       │   │   └── util/     # Format rupiah/tanggal, link WA/IG
│       │   ├── module_auth/
│       │   ├── module_catalog/
│       │   ├── module_cart/
│       │   └── module_order/
│       └── test/             # Unit test ViewModel (JUnit + MockK)
├── backend/                  # Laravel REST API
│   ├── app/Http/Controllers/ # 5 controller (satu per modul + Address)
│   ├── app/Models/           # User, Address, Category, Product, CartItem, Order, OrderItem
│   ├── database/migrations/  # 7 tabel + tabel token Sanctum
│   ├── database/seeders/     # Data awal (akun, produk, pesanan contoh)
│   └── routes/               # api.php memuat api_auth/catalog/cart/order.php
└── docs/
    └── TEMA_API.postman_collection.json
```

Setiap modul Android punya pola folder yang sama:

```
module_xxx/
├── data/        # interface Repository + RemoteXxxRepository (Retrofit) + FakeXxxRepository (data dummy)
├── di/          # Hilt module: menentukan implementasi Repository yang dipakai
├── ui/          # ViewModel + Composable screen
└── navigation/  # fungsi NavGraphBuilder.xxxGraph() yang mendaftarkan layar modul
```

---

## Menjalankan Backend

Kebutuhan: PHP 8.3 ke atas, Composer, MySQL.

```bash
cd backend
```

```bash
composer install
```

```bash
cp .env.example .env
```

```bash
php artisan key:generate
```

Buat database `tema_store` di MySQL, lalu sesuaikan `DB_USERNAME`/`DB_PASSWORD` di `.env` kalau MySQL kamu memakai password.

```bash
php artisan migrate:fresh --seed
```

```bash
php artisan storage:link
```

```bash
php artisan serve --host=0.0.0.0 --port=8000
```

Cek dengan membuka `http://127.0.0.1:8000/api/products`.

`migrate:fresh --seed` menghapus semua data lalu mengisinya ulang. Jalankan perintah ini kalau data uji sudah berantakan.

### Akun seed

| Peran | Email            | Password    |
| ----- | ---------------- | ----------- |
| ADMIN | admin@tema.id    | admin12345  |
| BUYER | roastery@tema.id | password123 |
| BUYER | kafe@tema.id     | password123 |

Seeder juga membuat 4 kategori, 4 produk (sesuai price list TEMA), alamat, dan 4 pesanan contoh berbagai status.

---

## Menjalankan Aplikasi Android

1. Buka folder root `MOBILE-APPS` di Android Studio, lalu tunggu Gradle sync selesai.
2. Pastikan backend sudah jalan (lihat bagian sebelumnya).
3. Jalankan konfigurasi `app` di emulator.

Base URL API diatur di `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/api/\"")
```

- **Emulator:** `10.0.2.2` adalah alamat laptop dari dalam emulator, jadi tidak perlu diubah.
- **HP asli:** ganti dengan IP laptop di Wi-Fi yang sama, misalnya `http://192.168.1.10:8000/api/`. Server wajib dijalankan dengan `--host=0.0.0.0`.

> **Penting, jangan naikkan `targetSdk` ke 37.** Di Android 17, aplikasi dengan targetSdk 37 wajib meminta izin runtime `ACCESS_LOCAL_NETWORK` untuk mengakses alamat lokal seperti `10.0.2.2`. Tanpa izin itu, login akan timeout. Karena itu `targetSdk` sengaja dibuat 36.

Kalau emulator gagal terhubung ("Network is unreachable"), nyalakan Wi-Fi/data emulator:

```bash
adb shell svc wifi enable
```

### Versi utama

Kotlin 2.4.21, AGP 9.4.1, Compose BOM 2025.12.00, Hilt 2.61, Retrofit 3.0.0, Navigation Compose 2.9.8, Coil 3.3.0, minSdk 26. Versi lengkap ada di `gradle/libs.versions.toml`. Navigation dan Coil sengaja tidak memakai versi terbaru karena versi terbaru membutuhkan compileSdk 37.1.

---

## Arsitektur Android

```
Composable Screen  ──(event)──▶  ViewModel  ──▶  Repository (interface)
      ▲                              │                 ├── RemoteXxxRepository → ApiService (Retrofit) → Laravel
      └──── StateFlow<UiState> ◀─────┘                 └── FakeXxxRepository (data dummy, untuk M1/test)
```

- **MVVM + Repository.** ViewModel hanya bergantung pada _interface_ repository, tidak pernah langsung ke Retrofit.
- **UiState.** `core/ui/UiState.kt` berisi `Idle`, `Loading`, `Success(data)`, dan `Error(message)`. Setiap layar wajib menampilkan loading dan error; pakai `LoadingContent`, `ErrorContent`, dan `EmptyContent` dari `core/ui/components/StateContent.kt`.
- **Tidak ada logika bisnis di Composable.** Validasi, kalkulasi, dan pemanggilan API dilakukan di ViewModel. Composable hanya menampilkan state dan meneruskan event.
- **Panggilan API** dibungkus `safeApiCall { api.xxx() }` sehingga hasilnya `Result<T>`. Kalau gagal, isinya `ApiException(message, code, fieldErrors)`; `fieldErrors` berisi pesan validasi 422 per field dan bisa ditampilkan di bawah input.
- **Token.** Setelah login, token disimpan di DataStore (`SessionStore`). `AuthInterceptor` otomatis menambahkan header `Authorization: Bearer ...`. Kalau server membalas 401, sesi dihapus dan aplikasi kembali ke layar login.
- **Navigasi.** Semua nama rute ada di `core/navigation/Routes.kt`. `TemaRoot` menentukan layar awal berdasarkan sesi: Login, Katalog (BUYER), atau Kelola Produk (ADMIN). Rute admin diblokir untuk BUYER, begitu juga sebaliknya.

### Ganti Remote ↔ Fake

Setiap modul memilih implementasi di folder `di/`, misalnya `module_catalog/di/CatalogModule.kt`:

```kotlin
@Binds abstract fun bindProductRepository(impl: RemoteProductRepository): ProductRepository
```

Ganti `RemoteProductRepository` dengan `FakeProductRepository` kalau ingin mencoba UI tanpa backend.

### Menambah layar baru (contoh di modul sendiri)

1. Tambahkan nama rute di `core/navigation/Routes.kt` (kontrak bersama, kabari tim).
2. Kalau butuh endpoint baru: tambahkan DTO di `core/network/Dto.kt` dan fungsi di `ApiService.kt`, lalu tambahkan endpoint-nya di controller dan route backend modulmu.
3. Tambahkan fungsi di interface Repository modul, lalu implementasikan di Remote dan Fake.
4. Buat ViewModel (`@HiltViewModel`) yang mengekspos `StateFlow<UiState<...>>`.
5. Buat Composable screen dengan `hiltViewModel()` dan `collectAsStateWithLifecycle()`.
6. Daftarkan screen di `navigation/XxxGraph.kt` modulmu.
7. Tulis unit test ViewModel di `app/src/test/.../module_xxx/`.

---

## REST API

Semua endpoint berawalan `/api` dan memakai format respons yang sama:

```json
{ "success": true, "message": "Login berhasil", "data": {}, "errors": null }
```

Kode HTTP: `200` OK, `201` dibuat, `401` tanpa/invalid token, `403` role salah, `404` tidak ditemukan, `422` validasi gagal (detail di `errors`), `500` error server.

| Modul     | Method       | Endpoint                                                                   | Akses                 |
| --------- | ------------ | -------------------------------------------------------------------------- | --------------------- |
| Auth      | POST         | `/register`                                                                | publik                |
| Auth      | POST         | `/login` (field `email` bisa diisi email atau nomor HP)                    | publik                |
| Auth      | POST         | `/logout`                                                                  | login                 |
| Auth      | GET / PUT    | `/profile`                                                                 | login                 |
| Auth      | GET / POST   | `/addresses`                                                               | login                 |
| Auth      | PUT / DELETE | `/addresses/{id}`                                                          | login (milik sendiri) |
| Katalog   | GET          | `/categories`                                                              | publik                |
| Katalog   | GET          | `/products?search=&category_id=&sort=price_asc\|price_desc`                | publik                |
| Katalog   | GET          | `/products/{id}`                                                           | publik                |
| Katalog   | POST         | `/products` (multipart, `image` opsional)                                  | ADMIN                 |
| Katalog   | PUT          | `/products/{id}` (multipart: kirim POST + `_method=PUT`)                   | ADMIN                 |
| Katalog   | DELETE       | `/products/{id}`                                                           | ADMIN                 |
| Keranjang | GET / POST   | `/cart`                                                                    | login                 |
| Keranjang | PUT / DELETE | `/cart/{productId}`                                                        | login                 |
| Keranjang | POST         | `/checkout` (`address_id`, `payment_method` TRANSFER\|COD, `notes`)        | login                 |
| Pesanan   | GET          | `/orders`, `/orders/{id}`                                                  | login                 |
| Pesanan   | PUT          | `/orders/{id}/cancel` (hanya PENDING)                                      | login                 |
| Pesanan   | POST         | `/orders/{id}/payment-proof` (multipart `image`, hanya TRANSFER + PENDING) | login                 |
| Pesanan   | GET          | `/admin/orders?status=`                                                    | ADMIN                 |
| Pesanan   | PUT          | `/admin/orders/{id}/status`                                                | ADMIN                 |
| Dev       | GET          | `/dev/token/{userId}` (hanya `APP_ENV=local`)                              | **hapus di M3**       |

Aturan bisnis penting:

- Checkout berjalan dalam `DB::transaction`: stok dicek dan dikunci (`lockForUpdate`), stok dikurangi, item pesanan dibuat, lalu keranjang dikosongkan.
- Transisi status pesanan: `PENDING → PAID / CANCELLED`, `PAID → PROCESSING / CANCELLED`, `PROCESSING → SHIPPED`, `SHIPPED → DONE`. Pembatalan mengembalikan stok.
- `order_items` menyimpan salinan nama dan harga produk, sehingga riwayat pesanan tidak berubah walaupun harga produk diubah atau produknya dihapus.

### Postman

Import `docs/TEMA_API.postman_collection.json`. Variabel `baseUrl` defaultnya `http://127.0.0.1:8000/api`. Jalankan **Login** dulu; token otomatis tersimpan ke `{{token}}` dan dipakai oleh request lain. Untuk mencoba endpoint admin, jalankan **Login (admin)**.

---

## Testing

Unit test ViewModel (JUnit + MockK + coroutines-test):

```bash
./gradlew testDebugUnitTest
```

Laporan HTML ada di `app/build/reports/tests/testDebugUnitTest/index.html`. Saat ini ada 15 test: Login (5), ProductDetail (3), Checkout (3), OrderHistory (4). Setiap modul sebaiknya menambah test untuk ViewModel lainnya.

Verifikasi yang diharapkan untuk setiap fitur: unit test ViewModel, request Postman untuk endpoint, dan uji manual di emulator.

---

## Aturan Git

- Setiap anggota bekerja di branch masing-masing; jangan membuat feature branch tambahan.
- Format pesan commit: `M2: <ringkasan>`, misalnya `M2: integrasi Retrofit, token DataStore, validasi server`.
- Jangan commit `backend/.env`, `local.properties`, folder `build/`, `vendor/`, atau kunci apa pun.
- File `.md` selain `README.md` tidak masuk repo.

## Yang Masih Perlu Dikerjakan

- **M3:** hapus route `/api/dev/token/{userId}` di `backend/routes/api.php`.
- Reset password (AUTH-06, prioritas Should) belum ada; saat ini "Lupa kata sandi?" mengarahkan ke WhatsApp TEMA.
- Tambah unit test untuk ViewModel yang belum dites (Register, Profile, Address, Catalog, Cart, AdminProduct, AdminOrder, OrderDetail).
- Fitur dari desain Figma yang tidak ada di PRD/skema dan belum dibuat: rating, kadar air/elevasi, ongkir otomatis, diskon, dan QRIS. Ongkir saat ini ditulis "dikonfirmasi admin".

## Penggunaan AI

Sebagian besar kode awal proyek ini dibuat dengan bantuan Claude Code (Anthropic). Sesuai ketentuan tugas, setiap anggota wajib memahami kode modulnya, menyesuaikannya, dan mencatat penggunaan AI di laporan.

## Kontak TEMA

WhatsApp 08777-9339-021  
Instagram `tema.Office_`
