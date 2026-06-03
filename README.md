# Walletnote

Walletnote adalah aplikasi Android untuk mencatat pengeluaran keuangan dan daftar belanjaan (shopping list), yang terintegrasi dengan REST API backend Laravel dan sistem Kalender Kustom untuk penandaan tanggal pengeluaran.

---

## 🚀 Fitur Utama

1. **Dashboard & Statistik**: Tampilan ringkasan anggaran, pengeluaran aktif, serta grafik statistik.
2. **Custom Grid Calendar**: Kalender grid kustom dengan penanda lingkaran biru muda (`#E0F2FE`) untuk tanggal-tanggal yang memiliki catatan transaksi (notes) dan lingkaran jingga (`#DA6B00`) untuk tanggal aktif terpilih.
3. **Shopping List & Deteksi Duplikat**: Mengelola item belanja secara real-time dengan pencegahan duplikasi data.
4. **Notifikasi Pintar**: Mengirimkan peringatan pengingat budget secara berkala.
5. **Persistensi Profil Multi-Akun**: Menyimpan profil lokal (seperti foto profil dan nama pengguna custom) yang aman per alamat email pada perangkat agar tidak terhapus saat melakukan logout.

---

## 🛠️ Tech Stack

* **Frontend**: Android Native (Kotlin), Retrofit2, Coroutines, RecyclerView (Custom Grid Layout).
* **Backend**: Laravel (PHP), Laravel Sanctum (Token Auth), MySQL.
* **Server Tunneling**: Ngrok.

---

## 📋 Panduan Instalasi & Setup

### 1. Setup Backend (Laravel API)
Backend berada di folder `/walletnote-api`.

1. Pindah ke direktori backend:
   ```bash
   cd walletnote-api
   ```
2. Install dependensi composer:
   ```bash
   composer install
   ```
3. Duplikat berkas `.env.example` ke `.env` lalu sesuaikan kredensial database MySQL Anda.
4. Generate key aplikasi:
   ```bash
   php artisan key:generate
   ```
5. Jalankan migrasi database:
   ```bash
   php artisan migrate
   ```
6. Jalankan server lokal:
   ```bash
   php artisan serve --port=8000
   ```
7. Expose server lokal ke internet menggunakan Ngrok (jika ingin diakses langsung dari HP/Emulator):
   ```bash
   ngrok http 8000
   ```
8. Salin URL publik Ngrok (misal `https://xxxx.ngrok-free.app`) dan gunakan sebagai baseUrl pada konfigurasi Retrofit Client di Android.

---

### 2. Setup Frontend (Android)
1. Buka folder root proyek (`/Walletnote`) menggunakan Android Studio.
2. Pastikan file `local.properties` sudah merujuk ke lokasi SDK Android lokal Anda.
3. Sinkronisasikan Gradle (`Sync Project with Gradle Files`).
4. Sesuaikan konstanta `BASE_URL` di `RetrofitClient.kt` dengan URL Ngrok backend Anda.
5. Jalankan aplikasi pada emulator atau perangkat fisik Android.

---

## 📬 Postman API Collection

Untuk mempermudah pengujian REST API, kami menyediakan file koleksi Postman di folder root:
* File: `Walletnote_API_Collection.postman_collection.json`

### Cara Menggunakan:
1. Buka aplikasi Postman.
2. Klik tombol **Import** di kiri atas.
3. Pilih berkas `Walletnote_API_Collection.postman_collection.json`.
4. Atur *Environment Variables* di Postman dengan nama `base_url` yang menunjuk ke endpoint API Anda (misal `https://xxxx.ngrok-free.app/api` atau `http://10.0.2.2:8000/api` untuk emulator).
5. Kredensial otentikasi Bearer Token akan otomatis tersimpan setelah Anda menembak endpoint Login.

---

## 📄 Lisensi
Proyek ini dilisensikan di bawah lisensi MIT. Silakan lihat berkas [LICENSE](LICENSE) untuk informasi lebih lanjut.
