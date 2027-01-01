<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryDestination.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

// Mengambil HTTP method
$method = $_SERVER['REQUEST_METHOD'] ?? '';

// Membatasi HTTP method
if (!in_array($method, ['POST', 'DELETE'], true)) {

    header('Allow: POST, DELETE');

    Response::error(
        'Method tidak diizinkan',
        405
    );

    exit;
}

try {

    // Membuka koneksi database
    $pdo = getConnection();

    // Memastikan pengguna merupakan traveler
    $user = Auth::requireTraveler($pdo);

    // ID traveler diambil dari token autentikasi
    $travelerId = (int) $user['id'];

    // Membaca request body
    $rawBody = file_get_contents('php://input');

    if ($rawBody === false || trim($rawBody) === '') {

        Response::error(
            'Request body wajib diisi',
            400
        );

        exit;
    }

    // Mengubah JSON menjadi objek PHP
    try {

        $body = json_decode(
            $rawBody,
            false,
            512,
            JSON_THROW_ON_ERROR
        );

    } catch (JsonException $e) {

        Response::error(
            'Format JSON tidak valid',
            400
        );

        exit;
    }

    // Memastikan request berupa objek JSON
    if (!is_object($body)) {

        Response::error(
            'Request body harus berupa objek JSON',
            400
        );

        exit;
    }

    // Mengambil ID hari dan destinasi
    $dayId = $body->day_id ?? null;

    $destinationId = $body->destinasi_id ?? null;

    // Validasi day_id
    if (!is_int($dayId) ||
        $dayId <= 0 ||
        $dayId > 2147483647) {

        Response::error(
            'day_id harus berupa bilangan bulat positif',
            400
        );

        exit;
    }

    // Validasi destinasi_id
    if (!is_int($destinationId) ||
        $destinationId <= 0 ||
        $destinationId > 2147483647) {

        Response::error(
            'destinasi_id harus berupa bilangan bulat positif',
            400
        );

        exit;
    }

    // Membuat objek model
    $model = new ItineraryDestination($pdo);

    // Menambahkan destinasi
    if ($method === 'POST') {

        $result = $model->addDestination(
            $travelerId,
            $dayId,
            $destinationId
        );

        Response::success(
            'Destinasi berhasil ditambahkan',
            $result,
            201
        );

        exit;
    }

    // Menghapus destinasi
    if ($method === 'DELETE') {

        $result = $model->removeDestination(
            $travelerId,
            $dayId,
            $destinationId
        );

        Response::success(
            'Destinasi berhasil dihapus',
            $result,
            200
        );

        exit;
    }

} catch (InvalidArgumentException $e) {

    // Input tidak valid
    Response::error(
        $e->getMessage(),
        400
    );

} catch (OutOfBoundsException $e) {

    // Data tidak ditemukan atau bukan milik traveler
    Response::error(
        $e->getMessage(),
        404
    );

} catch (DomainException $e) {

    // Destinasi sudah tercatat
    Response::error(
        $e->getMessage(),
        409
    );

} catch (Throwable $e) {

    // Mencatat error tanpa membocorkan informasi sensitif
    error_log(
        'Itinerary Destination API error: ' .
        get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}
