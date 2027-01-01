<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryTransport.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function validateItineraryTransportId(
    mixed $value,
    string $field
): int {
    if (
        !is_int($value) ||
        $value < 1 ||
        $value > 2147483647
    ) {
        throw new InvalidArgumentException(
            $field . ' harus berupa bilangan bulat positif yang valid.'
        );
    }

    return $value;
}

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if (!in_array($method, ['POST', 'DELETE'], true)) {
    header('Allow: POST, DELETE');

    Response::error(
        'HTTP method tidak diizinkan.',
        405
    );

    exit;
}

try {
    $pdo = getConnection();

    $user = Auth::requireTraveler($pdo);

    $travelerId = (int) $user['id'];

    $rawBody = file_get_contents('php://input');

    if (
        $rawBody === false ||
        trim($rawBody) === ''
    ) {
        throw new InvalidArgumentException(
            'Request body tidak boleh kosong.'
        );
    }

    try {
        $body = json_decode(
            $rawBody,
            false,
            512,
            JSON_THROW_ON_ERROR
        );
    } catch (JsonException $e) {
        throw new InvalidArgumentException(
            'Format JSON tidak valid.'
        );
    }

    if (!($body instanceof stdClass)) {
        throw new InvalidArgumentException(
            'Request body harus berupa objek JSON.'
        );
    }

    $dayId = validateItineraryTransportId(
        $body->day_id ?? null,
        'day_id'
    );

    $transportId = validateItineraryTransportId(
        $body->transport_id ?? null,
        'transport_id'
    );

    $model = new ItineraryTransport($pdo);

    if ($method === 'POST') {
        $result = $model->addTransport(
            $travelerId,
            $dayId,
            $transportId
        );

        Response::success(
            'Transportasi berhasil ditambahkan.',
            $result,
            201
        );

        exit;
    }

    if ($method === 'DELETE') {
        $result = $model->removeTransport(
            $travelerId,
            $dayId,
            $transportId
        );

        Response::success(
            'Transportasi berhasil dihapus.',
            $result,
            200
        );

        exit;
    }

} catch (InvalidArgumentException $e) {
    Response::error(
        $e->getMessage(),
        400
    );

} catch (OutOfBoundsException $e) {
    Response::error(
        $e->getMessage(),
        404
    );

} catch (DomainException $e) {
    Response::error(
        $e->getMessage(),
        409
    );

} catch (Throwable $e) {
    error_log(
        '[itinerary_transports.php] ' .
        get_class($e) . ': ' .
        $e->getMessage()
    );

    Response::error(
        'Terjadi kesalahan internal server.',
        500
    );
}