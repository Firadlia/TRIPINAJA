<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryBudget.php';

header('Cache-Control: no-store');

function validateBudgetItineraryId(
    mixed $value,
    bool $fromQuery = false
): int {
    if ($fromQuery) {
        if (
            !is_string($value) ||
            !preg_match('/\A[1-9][0-9]*\z/', $value)
        ) {
            throw new InvalidArgumentException(
                'itinerary_id tidak valid.'
            );
        }

        $value = filter_var(
            $value,
            FILTER_VALIDATE_INT,
            [
                'options' => [
                    'min_range' => 1,
                    'max_range' => 2147483647
                ]
            ]
        );
    }

    if (
        !is_int($value) ||
        $value < 1 ||
        $value > 2147483647
    ) {
        throw new InvalidArgumentException(
            'itinerary_id tidak valid.'
        );
    }

    return $value;
}

function readBudgetRequestBody(): array
{
    $rawBody = file_get_contents('php://input');

    if ($rawBody === false || trim($rawBody) === '') {
        throw new InvalidArgumentException(
            'Request body tidak boleh kosong.'
        );
    }

    try {
        $decoded = json_decode(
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

    if (!$decoded instanceof stdClass) {
        throw new InvalidArgumentException(
            'Request body harus berupa objek JSON.'
        );
    }

    return get_object_vars($decoded);
}

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if (!in_array(
    $method,
    ['GET', 'POST', 'DELETE'],
    true
)) {
    header('Allow: GET, POST, DELETE');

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

    $model = new ItineraryBudget($pdo);

    if ($method === 'GET') {
        $itineraryId = validateBudgetItineraryId(
            $_GET['id'] ?? null,
            true
        );

        $result = $model->getBudgetSummary(
            $travelerId,
            $itineraryId
        );

        Response::success(
            'Ringkasan anggaran berhasil diambil.',
            $result,
            200
        );

        exit;
    }

    $body = readBudgetRequestBody();

    $itineraryId = validateBudgetItineraryId(
        $body['itinerary_id'] ?? null
    );

    if ($method === 'POST') {
        if (!array_key_exists('budget', $body)) {
            throw new InvalidArgumentException(
                'Budget wajib diisi.'
            );
        }

        $result = $model->setBudget(
            $travelerId,
            $itineraryId,
            $body['budget']
        );

        $action = $result['action'];

        $message = match ($action) {
            'added' =>
                'Anggaran perjalanan berhasil ditambahkan.',

            'updated' =>
                'Anggaran perjalanan berhasil diperbarui.',

            'removed' =>
                'Anggaran perjalanan berhasil dihapus.',

            'unchanged' =>
                'Anggaran perjalanan tidak mengalami perubahan.',

            default =>
                'Anggaran perjalanan berhasil disimpan.'
        };

        $statusCode = $action === 'added'
            ? 201
            : 200;

        Response::success(
            $message,
            $result,
            $statusCode
        );

        exit;
    }

    if ($method === 'DELETE') {
        $result = $model->removeBudget(
            $travelerId,
            $itineraryId
        );

        $message = $result['action'] === 'unchanged'
            ? 'Anggaran perjalanan belum ditetapkan.'
            : 'Anggaran perjalanan berhasil dihapus.';

        Response::success(
            $message,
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

} catch (Throwable $e) {
    error_log(
        'Itinerary budget error: ' . get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server.',
        500
    );
}