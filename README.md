# TernakKU – UCP 2 PAM 2026

Aplikasi Android (Kotlin, Jetpack Compose, MVVM, Navigation Compose) + RESTful API (Node.js/Express, MySQL, JWT).

## Fitur
- Register & Login (JWT, token disimpan di DataStore, dikirim lewat header `Authorization: Bearer`)
- CRUDS katalog hewan: Create, Read, Update, Delete, Search
- Auto-logout jika token tidak valid/kadaluarsa (401/403)
- Penanganan error: validasi form, pesan error dari server, koneksi gagal

## Struktur (MVVM)
- `data/` model, remote (Retrofit), local (DataStore), repository
- `viewmodel/` AuthViewModel, HewanViewModel, HewanFormViewModel
- `ui/` screens (Compose), navigation (Navigation Compose), theme

## Menjalankan
1. Backend (branch `backend`): `npm install`, salin `.env.example` ke `.env`, isi kredensial MySQL, `npm run dev`.
2. Android: buka di Android Studio. Emulator memakai `http://10.0.2.2:3000/api/v1/`;
   HP fisik: ubah `BASE_URL` di `app/build.gradle.kts` ke IP laptop.
