# TRIPINAJA - System Architecture

## 1. Arsitektur Sistem

TRIPINAJA menggunakan tiga komponen utama:

    Browser
       |
    Java + Vaadin + Spring Boot
       |
    HTTP REST API / JSON
       |
    PHP Backend
       |
    PDO MySQL
       |
    MariaDB

Frontend bertanggung jawab terhadap antarmuka,
navigasi, interaksi pengguna, dan komunikasi API.

Backend bertanggung jawab terhadap autentikasi,
otorisasi, validasi, business logic, dan akses database.

Database menyimpan data pengguna, katalog perjalanan,
itinerary, agenda harian, serta anggaran.

## 2. Object-Oriented Programming

Implementasi OOP pada aplikasi mencakup:

- Class dan object untuk representasi entitas.
- Encapsulation melalui atribut dan method.
- Pemisahan tanggung jawab model, service, dan view.
- Penggunaan komponen serta pewarisan class Vaadin.
- Pemanfaatan object model dan service untuk
  komunikasi antarkomponen.

Frontend menggunakan package model, service, dan view.

Backend menggunakan pemisahan API, model, helper,
controller, dan konfigurasi.

## 3. Database

Database terdiri dari 12 tabel:

1. users
2. travelers
3. admins
4. auth_tokens
5. provinces
6. destinations
7. accommodations
8. transports
9. itineraries
10. itinerary_days
11. itinerary_day_destinations
12. itinerary_day_transports

Database menggunakan primary key, foreign key,
unique constraint, dan CHECK constraint.

Database pengumpulan memiliki 13 foreign key
dan 15 CHECK constraint.

## 4. Data Awal

- 38 provinsi.
- 190 destinasi.
- 190 akomodasi.
- 190 transportasi.
- 6 akun demo.
- 3 itinerary.
- 9 itinerary days.

Data katalog digunakan untuk demonstrasi akademik.

## 5. Autentikasi dan Otorisasi

Password pengguna disimpan dalam bentuk hash.

REST API menggunakan bearer token untuk endpoint
yang memerlukan autentikasi.

Akses dibedakan berdasarkan role Traveler dan Admin.

Itinerary dikaitkan dengan identitas pemiliknya.

Database pengumpulan tidak menyertakan token
autentikasi dari database development.

## 6. Perhitungan Biaya

Total biaya itinerary merupakan penjumlahan:

- Biaya destinasi.
- Biaya akomodasi dikalikan jumlah malam.
- Biaya transportasi yang dipilih.

Sisa anggaran = anggaran - estimasi biaya.

Persentase penggunaan anggaran =
estimasi biaya / anggaran x 100 persen.

Persentase dihitung apabila anggaran lebih besar dari nol.

## 7. Smart Recommendation

Modul rekomendasi menggunakan pendekatan
content-based dan rule-based berbasis data katalog.

Preferensi, rating, harga, provinsi, durasi, serta
anggaran digunakan dalam proses pemilihan kandidat.

Sistem menghasilkan alternatif itinerary dan
estimasi biaya yang dapat disimpan oleh Traveler.

Pendekatan ini bukan model machine learning terlatih
dan bukan algoritma optimasi rute geografis.

## 8. Portable Configuration

Konfigurasi database dan URL backend dapat disesuaikan
melalui environment variable.

Password database tidak ditanamkan dalam source code.

Script instalasi menggunakan akun database dengan
hak akses SELECT, INSERT, UPDATE, dan DELETE.

## 9. Batasan Sistem

- Berjalan dalam development mode untuk demonstrasi lokal.
- Tidak menyediakan transaksi pembayaran.
- Tidak menyediakan pemesanan perjalanan secara real-time.
- Harga katalog merupakan estimasi.
- Tidak menghitung waktu tempuh dan optimasi rute nyata.
- Belum dilakukan load testing atau production security audit.