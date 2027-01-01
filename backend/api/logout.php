<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Cache-Control: no-store');

// Memastikan request menggunakan POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    header('Allow: POST');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

try {

    // Membuka koneksi database
    $pdo = getConnection();

    // Memastikan pengguna telah terautentikasi
    Auth::requireAuth($pdo);

    // Mencabut token autentikasi
    $revoked = Auth::revokeToken($pdo);

    if (!$revoked) {

        Response::error(
            'Token tidak valid atau sudah dicabut',
            401
        );

        exit;
    }

    // Mengirim respons logout berhasil
    Response::success(
        'Logout berhasil',
        null,
        200
    );

} catch (Throwable $e) {

    error_log('Logout application error');

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}