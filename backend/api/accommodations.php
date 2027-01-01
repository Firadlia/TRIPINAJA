<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../models/Accommodation.php';

header('Cache-Control: no-store');

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    header('Allow: GET');
    Response::error('Metode HTTP tidak diizinkan.', 405);
    exit;
}

try {
    $pdo = getConnection();

    $model = new Accommodation($pdo);

    if (array_key_exists('id', $_GET)) {
        $rawId = $_GET['id'];

        if (!is_string($rawId)) {
            Response::error('ID akomodasi tidak valid.', 400);
            exit;
        }

        $id = filter_var(
            $rawId,
            FILTER_VALIDATE_INT,
            ['options' => [
                'min_range' => 1,
                'max_range' => 2147483647
            ]]
        );

        if ($id === false) {
            Response::error('ID akomodasi tidak valid.', 400);
            exit;
        }

        $accommodation = $model->getById($id);

        if ($accommodation === null) {
            Response::error('Akomodasi tidak ditemukan.', 404);
            exit;
        }

        Response::success(
            'Detail akomodasi berhasil diambil.',
            $accommodation
        );

        exit;
    }

    $search = null;
    $provinceId = null;
    $availableOnly = null;

    if (array_key_exists('search', $_GET)) {
        if (!is_string($_GET['search'])) {
            Response::error(
                'Parameter pencarian tidak valid.',
                400
            );
            exit;
        }

        $search = trim($_GET['search']);

        if (mb_strlen($search) > 150) {
            Response::error(
                'Kata pencarian maksimal 150 karakter.',
                400
            );
            exit;
        }
    }

    if (array_key_exists('province_id', $_GET)) {
        $rawProvinceId = $_GET['province_id'];

        if (!is_string($rawProvinceId)) {
            Response::error('ID provinsi tidak valid.', 400);
            exit;
        }

        $provinceId = filter_var(
            $rawProvinceId,
            FILTER_VALIDATE_INT,
            ['options' => [
                'min_range' => 1,
                'max_range' => 2147483647
            ]]
        );

        if ($provinceId === false) {
            Response::error('ID provinsi tidak valid.', 400);
            exit;
        }
    }

    if (array_key_exists('available_only', $_GET)) {
        $rawAvailable = $_GET['available_only'];

        if (
            !is_string($rawAvailable)
            || !in_array($rawAvailable, ['0', '1'], true)
        ) {
            Response::error(
                'Parameter available_only harus 0 atau 1.',
                400
            );
            exit;
        }

        $availableOnly = $rawAvailable === '1';
    }

    $accommodations = $model->getAll(
        $search,
        $provinceId,
        $availableOnly
    );

    Response::success(
        'Data akomodasi berhasil diambil.',
        $accommodations
    );

} catch (InvalidArgumentException $e) {
    Response::error($e->getMessage(), 400);

} catch (Throwable $e) {
    error_log(
        '[Accommodation API] ' . $e->getMessage()
    );

    Response::error(
        'Terjadi kesalahan pada server.',
        500
    );
}