<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../models/User.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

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

if (!is_string($data['name'] ?? null)
    || !is_string($data['email'] ?? null)
    || !is_string($data['password'] ?? null)
    || !is_string($data['confirm_password'] ?? null)) {

    Response::error(
        'Data registrasi wajib berupa teks',
        400
    );

    exit;
}

$name = trim($data['name']);
$email = trim($data['email']);
$password = $data['password'];
$confirmPassword = $data['confirm_password'];

if ($name === ''
    || $email === ''
    || $password === ''
    || $confirmPassword === '') {

    Response::error(
        'Semua field wajib diisi',
        400
    );

    exit;
}

if (mb_strlen($name) > 100) {
    Response::error(
        'Nama maksimal 100 karakter',
        400
    );

    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)
    || strlen($email) > 255) {

    Response::error(
        'Format email tidak valid',
        400
    );

    exit;
}

if (mb_strlen($password) < 8
    || strlen($password) > 72
    || str_contains($password, "\0")) {

    Response::error(
        'Password minimal 8 karakter, maksimal 72 byte, dan tidak boleh mengandung karakter null',
        400
    );

    exit;
}

if ($password !== $confirmPassword) {
    Response::error(
        'Konfirmasi password tidak sesuai',
        400
    );

    exit;
}

try {
    $pdo = getConnection();
    $user = new User($pdo);

    if ($user->findByEmail($email) !== null) {
        Response::error(
            'Email sudah terdaftar',
            409
        );

        exit;
    }

    $userId = $user->registerTraveler(
        $name,
        $email,
        $password
    );

    Response::success(
        'Registrasi berhasil',
        [
            'id' => $userId,
            'name' => $name,
            'email' => $email,
            'role' => 'traveler',
            'account_type' => 'regular'
        ],
        201
    );

} catch (PDOException $e) {
    if (($e->errorInfo[0] ?? '') === '23000'
        && (int) ($e->errorInfo[1] ?? 0) === 1062) {

        Response::error(
            'Data akun sudah terdaftar',
            409
        );

    } else {
        error_log('Registration database error');

        Response::error(
            'Registrasi gagal. Silakan coba kembali.',
            500
        );
    }

} catch (Throwable $e) {
    error_log('Registration application error');

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}
