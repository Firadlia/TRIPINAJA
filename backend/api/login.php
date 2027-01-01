<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/User.php';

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

// Memastikan format request adalah JSON
$contentType = strtolower(
    trim(explode(';', $_SERVER['CONTENT_TYPE'] ?? '')[0])
);

if ($contentType !== 'application/json') {

    Response::error(
        'Content-Type harus application/json',
        415
    );

    exit;
}

// Membaca data request
$input = file_get_contents('php://input');
$data = json_decode($input, true);

if (json_last_error() !== JSON_ERROR_NONE
    || !is_array($data)) {

    Response::error(
        'Format JSON tidak valid',
        400
    );

    exit;
}

// Memastikan email dan password berupa teks
if (!is_string($data['email'] ?? null)
    || !is_string($data['password'] ?? null)) {

    Response::error(
        'Email dan password wajib berupa teks',
        400
    );

    exit;
}

$email = trim($data['email']);
$password = $data['password'];

// Validasi input kosong
if ($email === '' || $password === '') {

    Response::error(
        'Email dan password wajib diisi',
        400
    );

    exit;
}

// Validasi format email
if (!filter_var($email, FILTER_VALIDATE_EMAIL)
    || strlen($email) > 255) {

    Response::error(
        'Format email tidak valid',
        400
    );

    exit;
}

// Validasi batas password bcrypt
if (strlen($password) > 72
    || str_contains($password, "\0")) {

    Response::error(
        'Email atau password salah',
        401
    );

    exit;
}

try {

    // Membuka koneksi database
    $pdo = getConnection();

    $userModel = new User($pdo);

    // Mencari pengguna berdasarkan email
    $user = $userModel->findByEmail($email);

    // Memeriksa email dan password
    if ($user === null
        || !password_verify(
            $password,
            $user['password']
        )) {

        Response::error(
            'Email atau password salah',
            401
        );

        exit;
    }

    // Memeriksa role admin
    $stmtAdmin = $pdo->prepare(
        'SELECT admin_level
         FROM admins
         WHERE user_id = :user_id'
    );

    $stmtAdmin->execute([
        ':user_id' => $user['id']
    ]);

    $admin = $stmtAdmin->fetch();

    // Memeriksa role traveler
    $stmtTraveler = $pdo->prepare(
        'SELECT account_type
         FROM travelers
         WHERE user_id = :user_id'
    );

    $stmtTraveler->execute([
        ':user_id' => $user['id']
    ]);

    $traveler = $stmtTraveler->fetch();

    // Menolak akun dengan dua role sekaligus
    if ($admin !== false && $traveler !== false) {

        Response::error(
            'Konfigurasi role akun tidak valid',
            403
        );

        exit;
    }

    // Menentukan role pengguna
    if ($admin !== false) {

        $role = 'admin';
        $accountType = null;
        $adminLevel = (int) $admin['admin_level'];

    } elseif ($traveler !== false) {

        $role = 'traveler';
        $accountType = $traveler['account_type'];
        $adminLevel = null;

    } else {

        Response::error(
            'Akun tidak memiliki role yang valid',
            403
        );

        exit;
    }

    // Membuat token autentikasi setelah login valid
    $tokenData = Auth::createToken(
        $pdo,
        (int) $user['id']
    );

    // Mengirim profil dan token tanpa password
    Response::success(
        'Login berhasil',
        [
            'id' => (int) $user['id'],
            'name' => $user['name'],
            'email' => $user['email'],
            'role' => $role,
            'account_type' => $accountType,
            'admin_level' => $adminLevel,
            'access_token' => $tokenData['access_token'],
            'token_type' => $tokenData['token_type'],
            'expires_in' => $tokenData['expires_in']
        ],
        200
    );

} catch (Throwable $e) {

    error_log('Login application error');

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}
