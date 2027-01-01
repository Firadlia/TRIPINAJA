# TRIPINAJA - Portable Verification Report

Tanggal pengujian: 30 Desember 2026

## 1. Environment Pengujian

Java: 27
Maven: 3.9.12
Spring Boot: 4.2.1
PHP: 8.2.12
MariaDB: 10.4.32

Frontend: http://localhost:8081/
Backend: http://127.0.0.1:8002/
Database: tripinaja_package_test

Pengujian menggunakan database baru dan port terpisah
dari project development.

## 2. Verifikasi Source Code

- Java source files: 31.
- PHP source files: 41.
- PHP lint: 41/41 pada checkpoint integrasi.
- Java clean compilation: BUILD SUCCESS.
- Portable configuration compilation: BUILD SUCCESS.
- PowerShell installation scripts: 3/3 syntax PASS.

## 3. Verifikasi Database

- SQL hasil sanitasi berhasil diimpor.
- Akun database aplikasi berhasil dibuat.
- Database health check: PASS.
- Database name: tripinaja_package_test.
- Jumlah tabel: 12.
- Foreign key pada database sanitasi: 13.
- CHECK constraint pada database sanitasi: 15.
- Token autentikasi pada SQL pengumpulan: 0.

## 4. Verifikasi Backend

- PHP server startup: PASS.
- Health endpoint HTTP 200: PASS.
- PDO MySQL: tersedia.
- Database connection: connected.
- Demo Traveler login: PASS.
- Demo Admin login: PASS.
- Identity verification: 2/2 PASS.
- Role endpoint access: 2/2 PASS.

## 5. Verifikasi Frontend

- Spring Boot startup: PASS.
- Tomcat port 8081: PASS.
- Landing page: PASS.
- Traveler Dashboard: PASS.
- Itinerary list: PASS.
- Itinerary detail: PASS.
- Budget Dashboard: PASS.
- Admin Dashboard: PASS.
- Admin statistics: PASS.

## 6. Verifikasi Budget

Itinerary: Liburan ke Jawa Timur Part 2
Itinerary ID: 8
Durasi: 3 hari
Rincian hari: 3/3
Total anggaran: Rp1.000.000
Estimasi biaya: Rp490.000
Sisa anggaran: Rp510.000
Penggunaan anggaran: 49 persen

Hasil: PASS

## 7. Verifikasi Statistik Admin

Users: 6
Travelers: 5
Admins: 1
Provinces: 38
Destinations: 190
Accommodations: 190
Transports: 190
Itineraries: 3
Available accommodations: 190
Unavailable accommodations: 0

Hasil: PASS

## 8. Keterbatasan Pengujian

Pengujian portable dilakukan pada komputer development
menggunakan database baru dan port terisolasi.

Belum dilakukan instalasi pada komputer independen.

Pengujian runtime merupakan smoke test terhadap fitur
utama, bukan pengulangan seluruh pengujian integrasi.

Pengujian ownership sebelumnya membuktikan pembatasan
akses baca itinerary dan budget pada skenario yang diuji.
Tidak seluruh skenario mutation ownership, duplicate
registration, dan logout token revocation diuji eksplisit.

Kompilasi menggunakan opsi skipTests.
Hasil kompilasi bukan bukti automated test suite lulus.

Warning deprecated API dan reflective field mutation
masih ditemukan, tetapi tidak menghambat startup.

Aplikasi berjalan dalam development mode dan belum
divalidasi untuk deployment production.

## 9. Kesimpulan

Paket source code, database, dan startup script berhasil
dijalankan secara terintegrasi pada environment pengujian.

Fitur utama Traveler dan Administrator berhasil
diakses menggunakan akun demonstrasi.

PORTABLE RUNTIME VERIFICATION: PASS