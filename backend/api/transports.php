<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../models/Transport.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function validateTransportQueryId(
    mixed $value,
    string $field
): int {
    if (
        !is_string($value)
        || !preg_match('/^[1-9][0-9]*$/D', $value)
    ) {
        throw new InvalidArgumentException(
            $field . ' harus berupa bilangan bulat positif.'
        );
    }

    $validated = filter_var(
        $value,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 2147483647
            ]
        ]
    );

    if ($validated === false) {
        throw new InvalidArgumentException(
            $field . ' berada di luar rentang yang diizinkan.'
        );
    }

    return $validated;
}

function validateTransportQueryText(
    mixed $value,
    string $field,
    int $maxLength
): string {
    if (!is_string($value)) {
        throw new InvalidArgumentException(
            $field . ' harus berupa teks.'
        );
    }

    $value = trim($value);

    if (!mb_check_encoding($value, 'UTF-8')) {
        throw new InvalidArgumentException(
            $field . ' memiliki encoding yang tidak valid.'
        );
    }

    if (mb_strlen($value, 'UTF-8') > $maxLength) {
        throw new InvalidArgumentException(
            $field . ' maksimal ' . $maxLength . ' karakter.'
        );
    }

    return $value;
}

try {
    $method = $_SERVER['REQUEST_METHOD'] ?? '';

    if ($method !== 'GET') {
        header('Allow: GET');

        Response::error(
            'Method tidak diizinkan.',
            405
        );

        exit;
    }

    $pdo = getConnection();

    $model = new Transport($pdo);

    if (array_key_exists('id', $_GET)) {
        $transportId = validateTransportQueryId(
            $_GET['id'],
            'ID transportasi'
        );

        $transport = $model->getById($transportId);

        if ($transport === null) {
            Response::error(
                'Transportasi tidak ditemukan.',
                404
            );

            exit;
        }

        Response::success(
            'Detail transportasi berhasil diambil.',
            $transport,
            200
        );

        exit;
    }

    $search = null;
    $provinceId = null;
    $jenis = null;

    if (array_key_exists('search', $_GET)) {
        $search = validateTransportQueryText(
            $_GET['search'],
            'Kata pencarian',
            150
        );
    }

    if (array_key_exists('province_id', $_GET)) {
        $provinceId = validateTransportQueryId(
            $_GET['province_id'],
            'ID provinsi'
        );
    }

    if (array_key_exists('jenis', $_GET)) {
        $jenis = validateTransportQueryText(
            $_GET['jenis'],
            'Jenis transportasi',
            100
        );
    }

    $transports = $model->getAll(
        $search,
        $provinceId,
        $jenis
    );

    Response::success(
        'Data transportasi berhasil diambil.',
        $transports,
        200
    );

} catch (InvalidArgumentException $e) {
    Response::error(
        $e->getMessage(),
        400
    );

} catch (Throwable $e) {
    error_log(
        '[TRIPINAJA transports] ' . get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server.',
        500
    );
}