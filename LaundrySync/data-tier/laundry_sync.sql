CREATE DATABASE IF NOT EXISTS laundry_sync
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE laundry_sync;

CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','PETUGAS') NOT NULL DEFAULT 'PETUGAS',
    no_telepon VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL,
    alamat TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_pelanggan_nama (nama),
    INDEX idx_pelanggan_telepon (no_telepon)
);

-- Password demo admin123. Hash PBKDF2 dibuat oleh PasswordUtil Java saat server pertama kali berjalan.
-- Baris admin awal dibuat otomatis oleh SeedAdmin pada startup server.
