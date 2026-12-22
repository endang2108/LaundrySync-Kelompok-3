# LaundrySync – Anggota 1 (Modul Pengguna & Pelanggan)

Implementasi awal Java Swing + MVC pada Client Tier, Java HTTP Server + Service/DAO pada Application Tier, dan MySQL pada Data Tier.

## Persyaratan
- JDK 17 atau lebih baru
- Apache Maven 3.9+
- Laragon (MySQL)
- VS Code + Extension Pack for Java atau IntelliJ IDEA

## Struktur
- `client-tier/` : Java Swing, MVC, HTTP client, SwingWorker
- `application-tier/` : HTTP server, Service, DAO, JDBC
- `data-tier/laundry_sync.sql` : database dan tabel users serta pelanggan

## 1. Siapkan database
1. Buka Laragon, klik **Start All** (atau jalankan MySQL).
2. Buka HeidiSQL / phpMyAdmin / MySQL Workbench.
3. Jalankan seluruh isi `data-tier/laundry_sync.sql`.
4. Default konfigurasi database: host `localhost`, port `3306`, database `laundry_sync`, user `root`, password kosong.
5. Jika konfigurasi MySQL berbeda, ubah environment variable `DB_URL`, `DB_USER`, `DB_PASSWORD` atau sesuaikan `application-tier/src/main/resources/application.properties`.

## 2. Jalankan Application Tier terlebih dahulu
Buka terminal pada folder `application-tier`, jalankan:
```bash
mvn clean package
mvn exec:java
```
Server berjalan pada `http://localhost:8080`.

## 3. Jalankan Client Tier
Buka terminal kedua pada folder `client-tier`, jalankan:
```bash
mvn clean package
mvn exec:java
```
Client Swing akan terbuka.

## Akun awal
- Username: `admin`
- Password: `admin123`

Akun awal dibuat oleh SQL untuk kebutuhan demo. Ganti password setelah instalasi dan jangan gunakan konfigurasi demo untuk aplikasi produksi.

## Fitur yang tersedia
### Modul 1 – Pengguna
Login, daftar pengguna, tambah, edit, hapus, role Admin/Petugas.
### Modul 2 – Pelanggan
Daftar pelanggan, tambah, edit, hapus, pencarian nama/telepon.

### Dashboard
Kartu statistik (total pengguna, total pelanggan, pelanggan baru bulan ini, jumlah admin/petugas), grafik batang pelanggan baru 6 bulan terakhir, bar komposisi role, tabel pelanggan dan pengguna terbaru, serta tombol pintasan ke menu Pengguna dan Pelanggan. Data dari endpoint `GET /api/dashboard/summary`, dimuat lewat SwingWorker dan disegarkan otomatis tiap 60 detik.

## Catatan integrasi kelompok
- Nama tabel dan kolom perlu disepakati bersama anggota lain sebelum integrasi.
- Tabel transaksi, layanan, pembayaran, dan riwayat status akan ditambahkan/diintegrasikan oleh anggota pemilik modul.
- Riwayat transaksi pelanggan memerlukan tabel transaksi dan endpoint dari Anggota 2; belum diaktifkan pada starter ini.
- Fitur WebSocket merupakan bagian integrasi real-time kelompok (terutama Modul 6), bukan fitur inti Modul 1–2.
- Untuk keamanan produksi, tambahkan autentikasi token pada endpoint, HTTPS, pengelolaan secret, validasi server-side yang lebih lengkap, serta kebijakan penghapusan akun.

## Bukti untuk laporan
Ambil screenshot:
1. Server berjalan.
2. Login berhasil dan gagal.
3. Daftar pengguna serta proses Create/Update/Delete.
4. Daftar pelanggan serta proses Create/Update/Delete.
5. Saat operasi database berlangsung, UI tetap responsif (SwingWorker).
6. Repository GitHub dan commit milik masing-masing anggota.
