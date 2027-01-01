# TRIPINAJA
## Smart Travel Itinerary Planner

TRIPINAJA merupakan aplikasi perencanaan perjalanan wisata
yang membantu pengguna menjelajahi destinasi di Indonesia,
menyusun itinerary, memilih akomodasi dan transportasi,
serta mengelola anggaran perjalanan.

Aplikasi dikembangkan sebagai proyek tugas besar dengan
pendekatan Object-Oriented Programming dan arsitektur
frontend, REST API, serta database relasional.

## Fitur Utama

### Traveler
- Registrasi dan login.
- Katalog destinasi wisata.
- Katalog akomodasi.
- Katalog transportasi.
- Pembuatan dan pengelolaan itinerary.
- Pengelolaan agenda perjalanan harian.
- Perhitungan estimasi biaya perjalanan.
- Budget Dashboard.
- Rekomendasi itinerary berdasarkan preferensi dan budget.
- Pengelolaan profil dan perubahan password.

### Administrator
- Login administrator.
- Dashboard statistik.
- Pengelolaan data destinasi.
- Pengelolaan data akomodasi.
- Pengelolaan data transportasi.
- Pemantauan data pengguna.

## Teknologi

- Java 27
- Vaadin 25.4.1
- Spring Boot 4.2.1
- Apache Maven 3.9.12
- PHP 8.2.12
- MariaDB 10.4.32
- PDO MySQL
- REST API dan JSON
- Windows PowerShell

Versi di atas merupakan environment yang digunakan
dalam pengembangan dan pengujian aplikasi.

## Struktur Folder

    TRIPINAJA_FINAL_SUBMISSION/
    |-- frontend/
    |-- backend/
    |-- database/
    |   `-- tripinaja.sql
    |-- documentation/
    |-- scripts/
    |   |-- INSTALL_DATABASE.ps1
    |   |-- START_BACKEND.ps1
    |   `-- START_FRONTEND.ps1
    `-- README.md

## Persyaratan Instalasi

1. Windows dan PowerShell.
2. JDK 27 yang tersedia melalui PATH.
3. Apache Maven, disarankan versi 3.9.12.
4. XAMPP dengan PHP dan MySQL/MariaDB.
5. Ekstensi PHP PDO MySQL, mbstring, dan JSON.
6. Browser modern.
7. Koneksi internet untuk mengunduh dependensi Maven
   dan dependensi frontend apabila diperlukan.

## Cara Menjalankan Aplikasi

Ekstrak seluruh isi ZIP terlebih dahulu.

Buka PowerShell pada folder utama hasil ekstraksi.

### Langkah 1 - Database Server

Buka XAMPP Control Panel dan jalankan MySQL.

Port database default adalah 3306.

Apache tidak wajib dijalankan karena backend menggunakan
PHP built-in development server.

### Langkah 2 - Instalasi Database

Jalankan:

    powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\INSTALL_DATABASE.ps1"

Buat password database aplikasi dengan panjang
16 sampai 72 karakter berupa huruf dan angka.

Simpan password tersebut secara pribadi.

Script membuat database tripinaja_submission dan akun
tripinaja_app dengan hak akses terbatas.

Instalasi cukup dilakukan satu kali.

Jika root MariaDB menggunakan password, tambahkan
parameter -RootPassword.

Jika XAMPP berada di lokasi berbeda, gunakan
parameter -XamppPath sesuai lokasi instalasi.

Script tidak menimpa database atau akun yang sudah ada.
Jika instalasi gagal sebagian, periksa kondisi database
dan akun sebelum menjalankan ulang script.

### Langkah 3 - Menjalankan Backend

Buka tab PowerShell baru pada folder utama aplikasi.

    powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\START_BACKEND.ps1"

Masukkan password database yang dibuat pada langkah 2.

Biarkan terminal backend tetap terbuka.

Alamat backend:

    http://127.0.0.1:8001/

Health check:

    http://127.0.0.1:8001/health.php

Pastikan status success dan database connected.

### Langkah 4 - Menjalankan Frontend

Buka tab PowerShell baru pada folder utama aplikasi.

    powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\START_FRONTEND.ps1"

Script menggunakan Maven yang tersedia melalui PATH
atau Maven Wrapper sebagai alternatif.

Jika Maven Wrapper bermasalah, terutama pada path Windows
yang mengandung spasi, gunakan Maven terinstal dengan
parameter -MavenPath yang menunjuk ke mvn.cmd.

Tunggu hingga Spring Boot dan Tomcat selesai dijalankan.

Biarkan terminal frontend tetap terbuka.

### Langkah 5 - Membuka Aplikasi

Buka browser dan akses:

    http://localhost:8080/

## Akun Demonstrasi

| Role | Email | Password |
|---|---|---|
| Traveler | traveler.demo@example.com | TripinajaDemo2026! |
| Admin | admin.demo@example.com | TripinajaAdmin2026! |

Akun tersebut khusus demonstrasi lokal.

Password akun demo berbeda dengan password database.

Demo Traveler telah memiliki tiga itinerary contoh.

## Konfigurasi

Environment variable backend:

- TRIPINAJA_DB_HOST
- TRIPINAJA_DB_PORT
- TRIPINAJA_DB_NAME
- TRIPINAJA_DB_USER
- TRIPINAJA_DB_PASSWORD

Environment variable frontend:

- TRIPINAJA_BACKEND_URL

Script startup mengatur environment variable sesuai
parameter yang diberikan.

## Troubleshooting

### Database tidak terhubung

Pastikan MySQL berjalan, port database benar,
database telah diinstal, dan password database sesuai.

### Port backend sudah digunakan

Gunakan parameter -BackendPort pada START_BACKEND.ps1.

Sesuaikan parameter -BackendUrl pada START_FRONTEND.ps1.

### Port frontend sudah digunakan

Gunakan parameter -FrontendPort pada START_FRONTEND.ps1.

### Java atau Maven tidak ditemukan

Pastikan JDK 27 dan Maven telah terinstal.
Periksa java -version dan mvn -version.

### Dependensi gagal diunduh

Periksa koneksi internet dan akses Maven Central.

### Menghentikan aplikasi

Tekan Ctrl+C pada terminal frontend dan backend.

MySQL dapat dihentikan melalui XAMPP jika tidak sedang
digunakan oleh aplikasi lain.

## Catatan

Aplikasi ditujukan untuk demonstrasi akademik secara lokal.
Harga dan ketersediaan katalog merupakan data demonstrasi,
bukan informasi pemesanan secara real-time.

Aplikasi tidak melakukan transaksi pembayaran atau
pemesanan tiket dan akomodasi secara langsung.

Pengujian instalasi dilakukan pada database baru di
komputer pengembangan, bukan pada komputer independen.