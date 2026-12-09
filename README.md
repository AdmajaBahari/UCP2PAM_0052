# UCP2PAM_0052 - TernakKU

Aplikasi mobile manajemen peternakan **TernakKU** berbasis Kotlin (Jetpack Compose) yang terhubung ke RESTful API Node.js/Express + MySQL dengan autentikasi JWT.

- **Nama:** Admaja Bahari
- **NIM:** 0052
- **Mata kuliah:** Pemrograman Aplikasi Mobile (UCP 2)

## Branch

| Branch | Isi |
|--------|-----|
| `main` | Source code aplikasi mobile Kotlin |
| `backend` | Source code RESTful API (Node.js/Express + Sequelize + MySQL) |

## Fitur

- Register dan Login (JWT)
- Token disimpan secara lokal, jadi pengguna tidak perlu login ulang
- CRUDS katalog hewan:
  - **Create** - tambah hewan
  - **Read** - daftar dan detail hewan
  - **Update** - ubah data hewan
  - **Delete** - hapus hewan
  - **Search** - cari berdasarkan nama, jenis, atau status
- Logout otomatis jika token ditolak server (401/403)
- Penanganan error dan validasi input

## Teknologi

**Mobile (branch `main`)**
- Kotlin, Jetpack Compose (Material 3)
- Arsitektur MVVM (Model - Repository - ViewModel - View)
- Navigation Compose
- Retrofit + OkHttp (Bearer token interceptor + logging)
- DataStore / TokenManager untuk penyimpanan token

**Backend (branch `backend`)**
- Node.js, Express
- Sequelize ORM + MySQL
- JSON Web Token (middleware autentikasi)
- express-validator

## Struktur Project (Mobile)

```
app/src/main/java/com/example/ucp2/
├── data/
│   ├── local/        # TokenManager
│   ├── model/        # Data class request/response
│   ├── remote/       # ApiService, RetrofitClient
│   └── repository/   # AuthRepository, HewanRepository
├── navigation/       # Routes, AppNavigation
├── ui/
│   ├── components/   # Komponen UI (Neumorphism)
│   ├── screen/       # Login, Register, List, Form
│   ├── theme/
│   └── viewmodel/    # AuthViewModel, HewanListViewModel, HewanFormViewModel
└── MainActivity.kt
```

## Endpoint API

Base URL: `/api/v1`

| Method | Endpoint | Keterangan | Auth |
|--------|----------|------------|------|
| POST | `/auth/register` | Daftar akun | - |
| POST | `/auth/login` | Login, mengembalikan JWT | - |
| GET | `/hewan` | Ambil semua hewan | Bearer |
| GET | `/hewan/:id` | Ambil detail hewan | Bearer |
| POST | `/hewan` | Tambah hewan | Bearer |
| PUT | `/hewan/:id` | Ubah hewan | Bearer |
| DELETE | `/hewan/:id` | Hapus hewan | Bearer |

## Cara Menjalankan

### 1. Backend

```bash
git checkout backend
npm install
```

Buat file `.env` di root project:

```env
DB_NAME=ternak
DB_USER=root
DB_PASSWORD=isi_password_db
DB_HOST=localhost
DB_PORT=3306
PORT=3000
JWT_SECRET=isi_secret_kamu
```

Pastikan MySQL sudah berjalan dan database `ternak` sudah dibuat, lalu jalankan:

```bash
node src/index.js
```

Cek server di `http://localhost:3000/health`.

### 2. Aplikasi Mobile

1. Clone repo dan buka branch `main` di Android Studio.
2. Tunggu Gradle sync selesai.
3. Sesuaikan `BASE_URL` di `data/remote/RetrofitClient.kt`:
   - Emulator Android: `http://10.0.2.2:3000/api/v1/`
   - HP fisik: `http://<IP-laptop>:3000/api/v1/` (satu jaringan Wi-Fi)
4. Jalankan aplikasi (Run) di emulator atau perangkat.

## Alur Aplikasi

1. Pengguna membuka aplikasi. Jika token tersimpan, langsung ke daftar katalog. Jika belum, ke halaman Login.
2. Pengguna login atau register, lalu masuk ke daftar katalog hewan.
3. Dari daftar, pengguna dapat mencari, menambah, mengubah, dan menghapus hewan.
4. Tombol **Keluar** menghapus token dan kembali ke halaman Login.
