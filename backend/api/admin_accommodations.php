<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function adminAccommodationResponse(
    string $status,
    string $message,
    int $code,
    ?array $data = null
): void {
    http_response_code($code);

    echo json_encode([
        'status' => $status,
        'message' => $message,
        'data' => $data
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

function accommodationError(
    string $message,
    int $code = 422
): void {
    adminAccommodationResponse(
        'error',
        $message,
        $code
    );
}

function validateAccommodation(
    PDO $pdo,
    array $input
): array {

    $name = $input['name'] ?? null;
    $location = $input['lokasi'] ?? null;
    $availability = $input['status_ketersediaan'] ?? null;

    if (!is_string($name)
        || trim($name) === ''
        || mb_strlen(trim($name)) > 150) {

        accommodationError(
            'Nama akomodasi wajib diisi, maksimal 150 karakter.'
        );
    }

    if (!is_string($location)
        || trim($location) === ''
        || mb_strlen(trim($location)) > 255) {

        accommodationError(
            'Lokasi wajib diisi, maksimal 255 karakter.'
        );
    }

    if (!in_array($availability, [0, 1, '0', '1'], true)) {
        accommodationError(
            'Status ketersediaan harus 0 atau 1.'
        );
    }

    $provinceId = filter_var(
        $input['province_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($provinceId === false || $provinceId < 1) {
        accommodationError('Provinsi wajib dipilih.');
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*) FROM provinces
         WHERE province_id = ?'
    );

    $stmt->execute([$provinceId]);

    if ((int) $stmt->fetchColumn() !== 1) {
        accommodationError('Provinsi tidak ditemukan.');
    }

    $price = $input['harga_per_malam'] ?? null;
    $rating = $input['rating'] ?? null;

    if ((!is_string($price)
            && !is_int($price)
            && !is_float($price))
        || !preg_match(
            '/^\d{1,13}(\.\d{1,2})?$/D',
            (string) $price
        )) {

        accommodationError(
            'Harga tidak valid.'
        );
    }

    if ((!is_string($rating)
            && !is_int($rating)
            && !is_float($rating))
        || !preg_match(
            '/^[0-5](\.\d)?$/D',
            (string) $rating
        )
        || (float) $rating > 5) {

        accommodationError(
            'Rating harus antara 0 sampai 5.'
        );
    }

    return [
        'province_id' => $provinceId,
        'name' => trim($name),
        'lokasi' => trim($location),
        'status_ketersediaan' => (int) $availability,
        'harga_per_malam' => (string) $price,
        'rating' => (string) $rating
    ];
}

$pdo = null;

try {

    $pdo = getConnection();

    Auth::requireAdmin($pdo);

    $method = $_SERVER['REQUEST_METHOD'];

    if (!in_array(
        $method,
        ['GET', 'POST', 'PUT', 'DELETE'],
        true
    )) {
        header('Allow: GET, POST, PUT, DELETE');

        accommodationError(
            'Method tidak diizinkan.',
            405
        );
    }

    // ==========================================
    // READ
    // ==========================================

    if ($method === 'GET') {

        $stmt = $pdo->query(
            'SELECT
                d.accommodation_id,
                d.province_id,
                d.name,
                d.lokasi,
                d.status_ketersediaan,
                d.harga_per_malam,
                d.rating,
                p.name AS province_name
             FROM accommodations d
             LEFT JOIN provinces p
                ON d.province_id = p.province_id
             ORDER BY d.name ASC, d.accommodation_id ASC'
        );

        $accommodations = $stmt->fetchAll(
            PDO::FETCH_ASSOC
        );

        $provinces = $pdo->query(
            'SELECT province_id, name
             FROM provinces
             ORDER BY name ASC'
        )->fetchAll(PDO::FETCH_ASSOC);

        adminAccommodationResponse(
            'success',
            'Data akomodasi berhasil diambil.',
            200,
            [
                'accommodations' => $accommodations,
                'provinces' => $provinces,
                'total' => count($accommodations)
            ]
        );
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (!is_array($input)) {
        accommodationError(
            'Format request tidak valid.',
            400
        );
    }

    // ==========================================
    // CREATE
    // ==========================================

    if ($method === 'POST') {

        $data = validateAccommodation($pdo, $input);

        $stmt = $pdo->prepare(
            'INSERT INTO accommodations (
                province_id,
                name,
                lokasi,
                status_ketersediaan,
                harga_per_malam,
                rating
             ) VALUES (
                :province_id,
                :name,
                :lokasi,
                :status_ketersediaan,
                :harga_per_malam,
                :rating
             )'
        );

        $stmt->execute($data);

        adminAccommodationResponse(
            'success',
            'Akomodasi berhasil ditambahkan.',
            201,
            [
                'accommodation_id' =>
                    (int) $pdo->lastInsertId()
            ]
        );
    }

    // ==========================================
    // UPDATE AND DELETE VALIDATION
    // ==========================================

    $id = filter_var(
        $input['accommodation_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($id === false || $id < 1) {
        accommodationError(
            'ID akomodasi tidak valid.'
        );
    }

    $data = $method === 'PUT'
        ? validateAccommodation($pdo, $input)
        : null;

    $pdo->beginTransaction();

    $stmt = $pdo->prepare(
        'SELECT accommodation_id, harga_per_malam, province_id
         FROM accommodations
         WHERE accommodation_id = ?
         FOR UPDATE'
    );

    $stmt->execute([$id]);

    $existing = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$existing) {
        $pdo->rollBack();

        accommodationError(
            'Akomodasi tidak ditemukan.',
            404
        );
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*)
         FROM itinerary_days
         WHERE accommodation_id = ?'
    );

    $stmt->execute([$id]);

    $used = (int) $stmt->fetchColumn() > 0;

    // ==========================================
    // UPDATE
    // ==========================================

    if ($method === 'PUT') {

        if ($used && (
            (float) $existing['harga_per_malam']
                !== (float) $data['harga_per_malam']
            || (int) $existing['province_id']
                !== (int) $data['province_id']
        )) {

            $pdo->rollBack();

            accommodationError(
                'Harga dan provinsi tidak dapat diubah karena akomodasi sedang digunakan dalam itinerary.',
                409
            );
        }

        $data['accommodation_id'] = $id;

        $stmt = $pdo->prepare(
            'UPDATE accommodations SET
                province_id = :province_id,
                name = :name,
                lokasi = :lokasi,
                status_ketersediaan = :status_ketersediaan,
                harga_per_malam = :harga_per_malam,
                rating = :rating
             WHERE accommodation_id = :accommodation_id'
        );

        $stmt->execute($data);

        $pdo->commit();

        adminAccommodationResponse(
            'success',
            'Akomodasi berhasil diperbarui.',
            200,
            ['accommodation_id' => $id]
        );
    }

    // ==========================================
    // DELETE
    // ==========================================

    if ($used) {

        $pdo->rollBack();

        accommodationError(
            'Akomodasi tidak dapat dihapus karena sedang digunakan dalam itinerary.',
            409
        );
    }

    $stmt = $pdo->prepare(
        'DELETE FROM accommodations
         WHERE accommodation_id = ?'
    );

    $stmt->execute([$id]);

    $pdo->commit();

    adminAccommodationResponse(
        'success',
        'Akomodasi berhasil dihapus.',
        200,
        ['accommodation_id' => $id]
    );

} catch (Throwable $e) {

    if ($pdo instanceof PDO
        && $pdo->inTransaction()) {

        $pdo->rollBack();
    }

    error_log(
        'Admin accommodations error: '
        . $e->getMessage()
    );

    adminAccommodationResponse(
        'error',
        'Gagal memproses data akomodasi.',
        500
    );
}