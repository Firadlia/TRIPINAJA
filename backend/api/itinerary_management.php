<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/ItineraryManagement.php';

header('Cache-Control: no-store');

function validateManagementId(mixed $value): int
{
    if (
        !is_int($value) ||
        $value < 1 ||
        $value > 2147483647
    ) {
        throw new InvalidArgumentException(
            'itinerary_id harus berupa bilangan bulat positif.'
        );
    }

    return $value;
}

function readManagementBody(): object
{
    $raw = file_get_contents('php://input');

    if ($raw === false || trim($raw) === '') {
        throw new InvalidArgumentException(
            'Request body tidak boleh kosong.'
        );
    }

    try {
        $body = json_decode(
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

    if (!is_object($body)) {
        throw new InvalidArgumentException(
            'Request body harus berupa objek JSON.'
        );
    }

    return $body;
}

function validateManagementTitle(mixed $value): string
{
    if (!is_string($value)) {
        throw new InvalidArgumentException(
            'Judul itinerary harus berupa teks.'
        );
    }

    $title = trim($value);

    if (
        $title === '' ||
        !mb_check_encoding($title, 'UTF-8') ||
        mb_strlen($title, 'UTF-8') > 150
    ) {
        throw new InvalidArgumentException(
            'Judul harus terdiri dari 1 sampai 150 karakter.'
        );
    }

    return $title;
}

function validateManagementDuration(mixed $value): int
{
    if (
        !is_int($value) ||
        $value < 1 ||
        $value > 30
    ) {
        throw new InvalidArgumentException(
            'Durasi harus berupa bilangan bulat '
            . 'antara 1 sampai 30 hari.'
        );
    }

    return $value;
}

$method = $_SERVER['REQUEST_METHOD'] ?? '';

if (!in_array($method, ['PUT', 'DELETE'], true)) {

    header('Allow: PUT, DELETE');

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

    $body = readManagementBody();

    $itineraryId = validateManagementId(
        $body->itinerary_id ?? null
    );

    $management = new ItineraryManagement($pdo);

    if ($method === 'PUT') {

        $title = validateManagementTitle(
            $body->title ?? null
        );

        $totalHari = validateManagementDuration(
            $body->total_hari ?? null
        );

        $result = $management->update(
            $travelerId,
            $itineraryId,
            $title,
            $totalHari
        );

        $message = $result['action'] === 'unchanged'
            ? 'Tidak ada perubahan pada itinerary.'
            : 'Itinerary berhasil diperbarui.';

        Response::success(
            $message,
            $result,
            200
        );

        exit;
    }

    if ($method === 'DELETE') {

        $result = $management->delete(
            $travelerId,
            $itineraryId
        );

        Response::success(
            'Itinerary berhasil dihapus.',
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
        '[ItineraryManagement] '
        . get_class($e)
        . ': '
        . $e->getMessage()
    );

    Response::error(
        'Terjadi kesalahan saat mengelola itinerary.',
        500
    );
}