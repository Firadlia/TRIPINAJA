<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/Itinerary.php';

header('Cache-Control: no-store');

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if (!in_array($method, ['GET', 'POST'], true)) {

    header('Allow: GET, POST');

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

    // Identitas diperoleh dari token yang valid
    $travelerId = (int) $user['id'];

    $itineraryModel = new Itinerary($pdo);

    // =====================================
    // GET: Daftar dan detail itinerary
    // =====================================

    if ($method === 'GET') {

        // Mengambil detail itinerary
        if (array_key_exists('id', $_GET)) {

            $rawId = $_GET['id'];

            if (!is_string($rawId)) {

                Response::error(
                    'ID itinerary tidak valid',
                    400
                );

                exit;
            }

            $itineraryId = filter_var(
                $rawId,
                FILTER_VALIDATE_INT,
                [
                    'options' => [
                        'min_range' => 1,
                        'max_range' => 2147483647
                    ]
                ]
            );

            if ($itineraryId === false) {

                Response::error(
                    'ID itinerary tidak valid',
                    400
                );

                exit;
            }

            $itinerary = $itineraryModel->getById(
                $itineraryId,
                $travelerId
            );

            if ($itinerary === null) {

                Response::error(
                    'Itinerary tidak ditemukan',
                    404
                );

                exit;
            }

            Response::success(
                'Detail itinerary berhasil diambil',
                $itinerary
            );

            exit;
        }

        // Mengambil seluruh itinerary milik traveler
        $itineraries = $itineraryModel->getByTraveler(
            $travelerId
        );

        Response::success(
            'Daftar itinerary berhasil diambil',
            $itineraries
        );

        exit;
    }

    // =====================================
    // POST: Membuat itinerary baru
    // =====================================

    if ($method === 'POST') {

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
                'Content-Type harus application/json',
                415
            );

            exit;
        }

        $rawBody = file_get_contents('php://input');

        $data = json_decode($rawBody, true);

        if (
            json_last_error() !== JSON_ERROR_NONE ||
            !is_array($data)
        ) {

            Response::error(
                'Format JSON tidak valid',
                400
            );

            exit;
        }

        // Hanya menerima field yang diizinkan
        $allowedFields = [
            'title',
            'total_hari'
        ];

        $unknownFields = array_diff(
            array_keys($data),
            $allowedFields
        );

        if (!empty($unknownFields)) {

            Response::error(
                'Terdapat field yang tidak diizinkan',
                400
            );

            exit;
        }

        // Validasi tipe data judul
        if (
            !isset($data['title']) ||
            !is_string($data['title'])
        ) {

            Response::error(
                'Judul itinerary wajib diisi',
                400
            );

            exit;
        }

        // Validasi tipe data durasi
        if (
            !isset($data['total_hari']) ||
            !is_int($data['total_hari'])
        ) {

            Response::error(
                'Jumlah hari harus berupa bilangan bulat',
                400
            );

            exit;
        }

        $title = trim($data['title']);

        $totalHari = $data['total_hari'];

        // Membuat itinerary berdasarkan identitas token
        $itinerary = $itineraryModel->create(
            $travelerId,
            $title,
            $totalHari
        );

        Response::success(
            'Itinerary berhasil dibuat',
            $itinerary,
            201
        );

        exit;
    }

} catch (InvalidArgumentException $e) {

    Response::error(
        $e->getMessage(),
        400
    );

} catch (Throwable $e) {

    error_log(
        'Itinerary API error: ' .
        get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}