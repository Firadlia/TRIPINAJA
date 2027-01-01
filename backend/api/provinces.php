<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../models/Province.php';

// Hanya mengizinkan HTTP GET
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    header('Allow: GET');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

// Validasi parameter ID
$id = null;

if (array_key_exists('id', $_GET)) {

    $id = filter_var(
        $_GET['id'],
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1
            ]
        ]
    );

    if ($id === false) {

        Response::error(
            'ID provinsi harus berupa bilangan bulat positif',
            400
        );

        exit;
    }
}

try {

    $pdo = getConnection();

    $province = new Province($pdo);

    // Mengambil detail provinsi
    if ($id !== null) {

        $data = $province->getById($id);

        if ($data === null) {

            Response::error(
                'Provinsi tidak ditemukan',
                404
            );

            exit;
        }

        Response::success(
            'Detail provinsi berhasil diambil',
            $data
        );

        exit;
    }

    // Mengambil seluruh provinsi
    $data = $province->getAll();

    Response::success(
        'Data provinsi berhasil diambil',
        $data
    );

} catch (Throwable $e) {

    error_log(
        'Province API error: ' . $e->getMessage()
    );

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}
