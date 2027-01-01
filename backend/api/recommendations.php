<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/SmartRecommendation.php';

header('Cache-Control: no-store');

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if ($method !== 'POST') {

    header('Allow: POST');

    Response::error(
        'Method tidak diizinkan.',
        405
    );

    exit;
}

try {

    $pdo = getConnection();

    $user = Auth::requireTraveler($pdo);

    $travelerId = (int) $user['id'];

    $contentType = strtolower(
        trim(
            explode(
                ';',
                $_SERVER['CONTENT_TYPE'] ?? ''
            )[0]
        )
    );

    if ($contentType !== 'application/json') {

        Response::error(
            'Content-Type harus application/json.',
            415
        );

        exit;
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (
        json_last_error() !== JSON_ERROR_NONE ||
        !is_array($input)
    ) {

        Response::error(
            'Format request tidak valid.',
            400
        );

        exit;
    }

    $provinceId = filter_var(
        $input['province_id'] ?? null,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 2147483647
            ]
        ]
    );

    $duration = filter_var(
        $input['duration'] ?? null,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 30
            ]
        ]
    );

    $budget = filter_var(
        $input['budget'] ?? null,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 1000000000
            ]
        ]
    );

    if (
        $provinceId === false ||
        $duration === false ||
        $budget === false
    ) {

        Response::error(
            'Provinsi, durasi, atau budget tidak valid.',
            422
        );

        exit;
    }

    $preference = $input['preference'] ?? null;

    if ($preference !== null) {

        if (
            !is_string($preference) ||
            mb_strlen($preference) > 255
        ) {

            Response::error(
                'Preferensi maksimal 255 karakter.',
                422
            );

            exit;
        }

        $preference = trim($preference);
    }

    $model = new SmartRecommendation($pdo);

    $result = $model->generate(
        $travelerId,
        $provinceId,
        $duration,
        $budget,
        $preference
    );

    Response::success(
        'Rekomendasi perjalanan berhasil dibuat.',
        $result
    );

    exit;

} catch (DomainException $e) {

    Response::error(
        $e->getMessage(),
        422
    );

} catch (Throwable $e) {

    error_log('Smart recommendation processing error.');

    Response::error(
        'Rekomendasi belum dapat diproses.',
        500
    );
}