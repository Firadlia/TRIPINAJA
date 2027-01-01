<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryNote.php';

header('Cache-Control: no-store');

function validateNoteDayId(mixed $value): int
{
    if (
        !is_int($value) ||
        $value < 1 ||
        $value > 2147483647
    ) {
        throw new InvalidArgumentException(
            'day_id harus berupa bilangan bulat positif.'
        );
    }

    return $value;
}

function readNoteRequestBody(): array
{
    $raw = file_get_contents('php://input');

    if ($raw === false || trim($raw) === '') {
        throw new InvalidArgumentException(
            'Request body tidak boleh kosong.'
        );
    }

    try {
        $decoded = json_decode(
            $raw,
            false,
            512,
            JSON_THROW_ON_ERROR
        );
    } catch (JsonException $e) {
        throw new InvalidArgumentException(
            'Format JSON tidak valid.'
        );
    }

    if (!($decoded instanceof stdClass)) {
        throw new InvalidArgumentException(
            'Request body harus berupa objek JSON.'
        );
    }

    return get_object_vars($decoded);
}

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if (!in_array($method, ['POST', 'DELETE'], true)) {
    header('Allow: POST, DELETE');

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

    $body = readNoteRequestBody();

    $dayId = validateNoteDayId(
        $body['day_id'] ?? null
    );

    $model = new ItineraryNote($pdo);

    if ($method === 'POST') {

        if (
            !array_key_exists('catatan', $body) ||
            !is_string($body['catatan'])
        ) {
            throw new InvalidArgumentException(
                'catatan harus berupa teks.'
            );
        }

        $result = $model->saveNote(
            $travelerId,
            $dayId,
            $body['catatan']
        );

        $action = $result['action'];

        $message = match ($action) {
            'added' =>
                'Catatan perjalanan berhasil ditambahkan.',
            'updated' =>
                'Catatan perjalanan berhasil diperbarui.',
            'unchanged' =>
                'Catatan perjalanan tidak mengalami perubahan.',
            default =>
                'Catatan perjalanan berhasil disimpan.'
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

        $result = $model->removeNote(
            $travelerId,
            $dayId
        );

        Response::success(
            'Catatan perjalanan berhasil dihapus.',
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
        '[itinerary_notes] ' . get_class($e)
    );

    Response::error(
        'Terjadi kesalahan pada server.',
        500
    );
}