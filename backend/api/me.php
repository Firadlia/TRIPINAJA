<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';

// Mencegah penyimpanan respons autentikasi dalam cache
header('Cache-Control: no-store');

// Memastikan request menggunakan GET
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    header('Allow: GET');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

try {

    // Membuka koneksi database
    $pdo = getConnection();

    // Memvalidasi token autentikasi pengguna
    $user = Auth::requireAuth($pdo);

    // Mengirim profil pengguna yang terautentikasi
    Response::success(
        'Profil pengguna berhasil diambil',
        $user,
        200
    );

} catch (Throwable $e) {

    error_log('Authentication profile error');

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}