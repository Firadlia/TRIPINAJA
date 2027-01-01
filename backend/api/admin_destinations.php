<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function adminDestinationResponse(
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

function destinationError(
    string $message,
    int $code = 422
): void {
    adminDestinationResponse(
        'error',
        $message,
        $code
    );
}

function validateDestination(
    PDO $pdo,
    array $input
): array {

    $name = $input['name'] ?? null;
    $location = $input['lokasi'] ?? null;
    $description = $input['deskripsi'] ?? '';

    if (!is_string($name)
        || trim($name) === ''
        || mb_strlen(trim($name)) > 150) {

        destinationError(
            'Nama destinasi wajib diisi, maksimal 150 karakter.'
        );
    }

    if (!is_string($location)
        || trim($location) === ''
        || mb_strlen(trim($location)) > 255) {

        destinationError(
            'Lokasi wajib diisi, maksimal 255 karakter.'
        );
    }

    if (!is_string($description)
        || mb_strlen($description) > 5000) {

        destinationError(
            'Deskripsi maksimal 5000 karakter.'
        );
    }

    $provinceId = filter_var(
        $input['province_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($provinceId === false || $provinceId < 1) {
        destinationError('Provinsi wajib dipilih.');
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*) FROM provinces
         WHERE province_id = ?'
    );

    $stmt->execute([$provinceId]);

    if ((int) $stmt->fetchColumn() !== 1) {
        destinationError('Provinsi tidak ditemukan.');
    }

    $price = $input['harga'] ?? null;
    $rating = $input['rating'] ?? null;

    if ((!is_string($price)
            && !is_int($price)
            && !is_float($price))
        || !preg_match(
            '/^\d{1,13}(\.\d{1,2})?$/D',
            (string) $price
        )) {

        destinationError(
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

        destinationError(
            'Rating harus antara 0 sampai 5.'
        );
    }

    return [
        'province_id' => $provinceId,
        'name' => trim($name),
        'lokasi' => trim($location),
        'deskripsi' => trim($description),
        'harga' => (string) $price,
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

        destinationError(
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
                d.destinasi_id,
                d.province_id,
                d.name,
                d.lokasi,
                d.deskripsi,
                d.harga,
                d.rating,
                p.name AS province_name
             FROM destinations d
             LEFT JOIN provinces p
                ON d.province_id = p.province_id
             ORDER BY d.name ASC, d.destinasi_id ASC'
        );

        $destinations = $stmt->fetchAll(
            PDO::FETCH_ASSOC
        );

        $provinces = $pdo->query(
            'SELECT province_id, name
             FROM provinces
             ORDER BY name ASC'
        )->fetchAll(PDO::FETCH_ASSOC);

        adminDestinationResponse(
            'success',
            'Data destinasi berhasil diambil.',
            200,
            [
                'destinations' => $destinations,
                'provinces' => $provinces,
                'total' => count($destinations)
            ]
        );
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (!is_array($input)) {
        destinationError(
            'Format request tidak valid.',
            400
        );
    }

    // ==========================================
    // CREATE
    // ==========================================

    if ($method === 'POST') {

        $data = validateDestination($pdo, $input);

        $stmt = $pdo->prepare(
            'INSERT INTO destinations (
                province_id,
                name,
                lokasi,
                deskripsi,
                harga,
                rating
             ) VALUES (
                :province_id,
                :name,
                :lokasi,
                :deskripsi,
                :harga,
                :rating
             )'
        );

        $stmt->execute($data);

        adminDestinationResponse(
            'success',
            'Destinasi berhasil ditambahkan.',
            201,
            [
                'destinasi_id' =>
                    (int) $pdo->lastInsertId()
            ]
        );
    }

    // ==========================================
    // UPDATE AND DELETE VALIDATION
    // ==========================================

    $id = filter_var(
        $input['destinasi_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($id === false || $id < 1) {
        destinationError(
            'ID destinasi tidak valid.'
        );
    }

    $data = $method === 'PUT'
        ? validateDestination($pdo, $input)
        : null;

    $pdo->beginTransaction();

    $stmt = $pdo->prepare(
        'SELECT destinasi_id, harga, province_id
         FROM destinations
         WHERE destinasi_id = ?
         FOR UPDATE'
    );

    $stmt->execute([$id]);

    $existing = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$existing) {
        $pdo->rollBack();

        destinationError(
            'Destinasi tidak ditemukan.',
            404
        );
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*)
         FROM itinerary_day_destinations
         WHERE destinasi_id = ?'
    );

    $stmt->execute([$id]);

    $used = (int) $stmt->fetchColumn() > 0;

    // ==========================================
    // UPDATE
    // ==========================================

    if ($method === 'PUT') {

        if ($used && (
            (float) $existing['harga']
                !== (float) $data['harga']
            || (int) $existing['province_id']
                !== (int) $data['province_id']
        )) {

            $pdo->rollBack();

            destinationError(
                'Harga dan provinsi tidak dapat diubah karena destinasi sedang digunakan dalam itinerary.',
                409
            );
        }

        $data['destinasi_id'] = $id;

        $stmt = $pdo->prepare(
            'UPDATE destinations SET
                province_id = :province_id,
                name = :name,
                lokasi = :lokasi,
                deskripsi = :deskripsi,
                harga = :harga,
                rating = :rating
             WHERE destinasi_id = :destinasi_id'
        );

        $stmt->execute($data);

        $pdo->commit();

        adminDestinationResponse(
            'success',
            'Destinasi berhasil diperbarui.',
            200,
            ['destinasi_id' => $id]
        );
    }

    // ==========================================
    // DELETE
    // ==========================================

    if ($used) {

        $pdo->rollBack();

        destinationError(
            'Destinasi tidak dapat dihapus karena sedang digunakan dalam itinerary.',
            409
        );
    }

    $stmt = $pdo->prepare(
        'DELETE FROM destinations
         WHERE destinasi_id = ?'
    );

    $stmt->execute([$id]);

    $pdo->commit();

    adminDestinationResponse(
        'success',
        'Destinasi berhasil dihapus.',
        200,
        ['destinasi_id' => $id]
    );

} catch (Throwable $e) {

    if ($pdo instanceof PDO
        && $pdo->inTransaction()) {

        $pdo->rollBack();
    }

    error_log(
        'Admin destinations error: '
        . $e->getMessage()
    );

    adminDestinationResponse(
        'error',
        'Gagal memproses data destinasi.',
        500
    );
}