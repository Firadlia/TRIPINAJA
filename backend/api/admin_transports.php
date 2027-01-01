<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function transportResponse(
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

function transportError(
    string $message,
    int $code = 422
): void {
    transportResponse('error', $message, $code);
}

function validateTransport(
    PDO $pdo,
    array $input
): array {

    $type = $input['jenis'] ?? null;
    $provider = $input['provider'] ?? null;
    $price = $input['harga'] ?? null;

    if (!is_string($type)
        || trim($type) === ''
        || mb_strlen(trim($type)) > 100) {

        transportError(
            'Jenis transportasi wajib diisi, maksimal 100 karakter.'
        );
    }

    if (!is_string($provider)
        || trim($provider) === ''
        || mb_strlen(trim($provider)) > 150) {

        transportError(
            'Provider wajib diisi, maksimal 150 karakter.'
        );
    }

    $provinceId = filter_var(
        $input['province_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($provinceId === false || $provinceId < 1) {
        transportError('Provinsi wajib dipilih.');
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*) FROM provinces
         WHERE province_id = ?'
    );

    $stmt->execute([$provinceId]);

    if ((int) $stmt->fetchColumn() !== 1) {
        transportError('Provinsi tidak ditemukan.');
    }

    if ((!is_string($price)
            && !is_int($price)
            && !is_float($price))
        || !preg_match(
            '/^\d{1,13}(\.\d{1,2})?$/D',
            (string) $price
        )) {

        transportError('Harga tidak valid.');
    }

    return [
        'province_id' => $provinceId,
        'jenis' => trim($type),
        'provider' => trim($provider),
        'harga' => (string) $price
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

        transportError(
            'Method tidak diizinkan.',
            405
        );
    }

    // READ

    if ($method === 'GET') {

        $stmt = $pdo->query(
            'SELECT
                t.transport_id,
                t.province_id,
                t.jenis,
                t.provider,
                t.harga,
                p.name AS province_name
             FROM transports t
             LEFT JOIN provinces p
                ON t.province_id = p.province_id
             ORDER BY t.provider ASC, t.transport_id ASC'
        );

        $transports = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $provinces = $pdo->query(
            'SELECT province_id, name
             FROM provinces
             ORDER BY name ASC'
        )->fetchAll(PDO::FETCH_ASSOC);

        $types = $pdo->query(
            'SELECT DISTINCT jenis
             FROM transports
             ORDER BY jenis ASC'
        )->fetchAll(PDO::FETCH_COLUMN);

        transportResponse(
            'success',
            'Data transportasi berhasil diambil.',
            200,
            [
                'transports' => $transports,
                'provinces' => $provinces,
                'types' => $types,
                'total' => count($transports)
            ]
        );
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (!is_array($input)) {
        transportError(
            'Format request tidak valid.',
            400
        );
    }

    // CREATE

    if ($method === 'POST') {

        $data = validateTransport($pdo, $input);

        $stmt = $pdo->prepare(
            'INSERT INTO transports (
                province_id,
                jenis,
                provider,
                harga
             ) VALUES (
                :province_id,
                :jenis,
                :provider,
                :harga
             )'
        );

        $stmt->execute($data);

        transportResponse(
            'success',
            'Transportasi berhasil ditambahkan.',
            201,
            [
                'transport_id' =>
                    (int) $pdo->lastInsertId()
            ]
        );
    }

    // UPDATE AND DELETE VALIDATION

    $id = filter_var(
        $input['transport_id'] ?? null,
        FILTER_VALIDATE_INT
    );

    if ($id === false || $id < 1) {
        transportError('ID transportasi tidak valid.');
    }

    $data = $method === 'PUT'
        ? validateTransport($pdo, $input)
        : null;

    $pdo->beginTransaction();

    $stmt = $pdo->prepare(
        'SELECT transport_id, harga, province_id
         FROM transports
         WHERE transport_id = ?
         FOR UPDATE'
    );

    $stmt->execute([$id]);

    $existing = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$existing) {

        $pdo->rollBack();

        transportError(
            'Transportasi tidak ditemukan.',
            404
        );
    }

    $stmt = $pdo->prepare(
        'SELECT COUNT(*)
         FROM itinerary_day_transports
         WHERE transport_id = ?'
    );

    $stmt->execute([$id]);

    $used = (int) $stmt->fetchColumn() > 0;

    // UPDATE

    if ($method === 'PUT') {

        if ($used && (
            (float) $existing['harga']
                !== (float) $data['harga']
            || (int) $existing['province_id']
                !== (int) $data['province_id']
        )) {

            $pdo->rollBack();

            transportError(
                'Harga dan provinsi tidak dapat diubah karena transportasi sedang digunakan dalam itinerary.',
                409
            );
        }

        $data['transport_id'] = $id;

        $stmt = $pdo->prepare(
            'UPDATE transports SET
                province_id = :province_id,
                jenis = :jenis,
                provider = :provider,
                harga = :harga
             WHERE transport_id = :transport_id'
        );

        $stmt->execute($data);

        $pdo->commit();

        transportResponse(
            'success',
            'Transportasi berhasil diperbarui.',
            200,
            ['transport_id' => $id]
        );
    }

    // DELETE

    if ($used) {

        $pdo->rollBack();

        transportError(
            'Transportasi tidak dapat dihapus karena sedang digunakan dalam itinerary.',
            409
        );
    }

    $stmt = $pdo->prepare(
        'DELETE FROM transports
         WHERE transport_id = ?'
    );

    $stmt->execute([$id]);

    $pdo->commit();

    transportResponse(
        'success',
        'Transportasi berhasil dihapus.',
        200,
        ['transport_id' => $id]
    );

} catch (Throwable $e) {

    if ($pdo instanceof PDO
        && $pdo->inTransaction()) {

        $pdo->rollBack();
    }

    error_log(
        'Admin transports error: '
        . $e->getMessage()
    );

    transportResponse(
        'error',
        'Gagal memproses data transportasi.',
        500
    );
}