<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../controllers/DestinationController.php';

// ==========================================
// VALIDASI HTTP METHOD
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    header('Allow: GET');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

// ==========================================
// VALIDASI PARAMETER
// ==========================================

$id = null;
$filters = [];

// Menolak parameter berbentuk array
$allowedParameters = [
    'id',
    'search',
    'province_id',
    'min_price',
    'max_price',
    'min_rating',
    'sort'
];

foreach ($_GET as $key => $value) {

    if (!in_array($key, $allowedParameters, true)
        || !is_string($value)) {

        Response::error(
            'Parameter tidak valid: ' . $key,
            400
        );

        exit;
    }
}

// Validasi ID destinasi
if (isset($_GET['id'])) {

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
            'ID destinasi tidak valid',
            400
        );

        exit;
    }

    // Detail destinasi tidak digabung dengan filter
    if (count($_GET) > 1) {

        Response::error(
            'Parameter id tidak boleh digabung dengan filter',
            400
        );

        exit;
    }
}

// Validasi kata kunci pencarian
if (isset($_GET['search'])) {

    $search = trim($_GET['search']);

    if (mb_strlen($search) > 150) {

        Response::error(
            'Kata kunci maksimal 150 karakter',
            400
        );

        exit;
    }

    $filters['search'] = $search;
}

// Validasi ID provinsi
if (isset($_GET['province_id'])) {

    $provinceId = filter_var(
        $_GET['province_id'],
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1
            ]
        ]
    );

    if ($provinceId === false) {

        Response::error(
            'ID provinsi tidak valid',
            400
        );

        exit;
    }

    $filters['province_id'] = $provinceId;
}

// Validasi harga minimum dan maksimum
foreach (['min_price', 'max_price'] as $key) {

    if (isset($_GET[$key])) {

        $value = $_GET[$key];

        if (!preg_match(
            '/^\d{1,13}(\.\d{1,2})?$/D',
            $value
        )) {

            Response::error(
                'Parameter ' . $key
                . ' harus berupa harga nonnegatif yang valid',
                400
            );

            exit;
        }

        $filters[$key] = $value;
    }
}

// Validasi rentang harga
if (isset($filters['min_price'])
    && isset($filters['max_price'])
    && (float) $filters['min_price']
        > (float) $filters['max_price']) {

    Response::error(
        'Harga minimum tidak boleh melebihi harga maksimum',
        400
    );

    exit;
}

// Validasi rating minimum
if (isset($_GET['min_rating'])) {

    $rating = $_GET['min_rating'];

    if (!preg_match('/^\d+(\.\d+)?$/D', $rating)
        || (float) $rating < 0
        || (float) $rating > 5) {

        Response::error(
            'Rating harus berada pada rentang 0 sampai 5',
            400
        );

        exit;
    }

    $filters['min_rating'] = $rating;
}

// Validasi pengurutan
if (isset($_GET['sort'])) {

    $allowedSort = [
        'name_asc',
        'name_desc',
        'price_asc',
        'price_desc',
        'rating_asc',
        'rating_desc'
    ];

    if (!in_array(
        $_GET['sort'],
        $allowedSort,
        true
    )) {

        Response::error(
            'Pilihan pengurutan tidak valid',
            400
        );

        exit;
    }

    $filters['sort'] = $_GET['sort'];
}

// ==========================================
// MENJALANKAN CONTROLLER
// ==========================================

try {

    $pdo = getConnection();

    $controller = new DestinationController($pdo);

    if ($id !== null) {

        $controller->show($id);

    } else {

        $controller->index($filters);
    }

} catch (Throwable $e) {

    error_log(
        'Destination API error: '
        . $e->getMessage()
    );

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}
