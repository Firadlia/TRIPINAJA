<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryAccommodation.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

// Mengambil HTTP method
$method = $_SERVER['REQUEST_METHOD'] ?? '';

// Membatasi metode yang diizinkan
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

    // Identitas traveler diambil dari token
    $travelerId = (int) $user['id'];

    // Membaca request body
    $rawBody = file_get_contents('php://input');

    if (
        $rawBody === false ||
        trim($rawBody) === ''
    ) {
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

    // Mengambil ID hari perjalanan
    $dayId = $body->day_id ?? null;

    // Memvalidasi day_id
    if (
        !is_int($dayId) ||
        $dayId <= 0 ||
        $dayId > 2147483647
    ) {
        Response::error(
            'day_id harus berupa bilangan bulat positif',
            400
        );

        exit;
    }

    // Membuat objek model
    $model = new ItineraryAccommodation($pdo);

    // ==========================================
    // POST: Memilih atau memperbarui akomodasi
    // ==========================================

    if ($method === 'POST') {

        $accommodationId =
            $body->accommodation_id ?? null;

        $jumlahMalam =
            $body->jumlah_malam ?? null;

        // Memvalidasi accommodation_id
        if (
            !is_int($accommodationId) ||
            $accommodationId <= 0 ||
            $accommodationId > 2147483647
        ) {
            Response::error(
                'accommodation_id harus berupa bilangan bulat positif',
                400
            );

            exit;
        }

        // Memvalidasi jumlah malam
        if (
            !is_int($jumlahMalam) ||
            $jumlahMalam < 1 ||
            $jumlahMalam > 29
        ) {
            Response::error(
                'jumlah_malam harus berupa bilangan bulat antara 1 sampai 29',
                400
            );

            exit;
        }

        // Menyimpan atau memperbarui akomodasi
        $result = $model->setAccommodation(
            $travelerId,
            $dayId,
            $accommodationId,
            $jumlahMalam
        );

        // Menentukan respons berdasarkan perubahan
        switch ($result['action']) {

            case 'added':

                Response::success(
                    'Akomodasi berhasil ditambahkan',
                    $result,
                    201
                );

                break;

            case 'replaced':

                Response::success(
                    'Akomodasi berhasil diganti',
                    $result,
                    200
                );

                break;

            case 'updated':

                Response::success(
                    'Jumlah malam berhasil diperbarui',
                    $result,
                    200
                );

                break;

            case 'unchanged':

                Response::success(
                    'Pilihan akomodasi tidak berubah',
                    $result,
                    200
                );

                break;

            default:

                throw new RuntimeException(
                    'Jenis perubahan akomodasi tidak dikenali'
                );
        }

        exit;
    }

    // ==========================================
    // DELETE: Menghapus pilihan akomodasi
    // ==========================================

    if ($method === 'DELETE') {

        $result = $model->removeAccommodation(
            $travelerId,
            $dayId
        );

        Response::success(
            'Akomodasi berhasil dihapus',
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

    // Konflik ketersediaan atau alokasi malam
    Response::error(
        $e->getMessage(),
        409
    );

} catch (Throwable $e) {

    // Mencatat error tanpa membocorkan informasi sensitif
    error_log(
        'Itinerary Accommodation API error: ' .
        get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server',
        500
    );
}