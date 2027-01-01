<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function dashboardResponse(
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

try {
    if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
        header('Allow: GET');

        dashboardResponse(
            'error',
            'Method tidak diizinkan.',
            405
        );
    }

    $pdo = getConnection();

    // Hanya Admin yang dapat mengakses dashboard.
    $admin = Auth::requireAdmin($pdo);

    // Mengambil statistik dari database.
    $stmt = $pdo->query(
        'SELECT
            (SELECT COUNT(*) FROM users)
                AS total_users,
            (SELECT COUNT(*) FROM travelers)
                AS total_travelers,
            (SELECT COUNT(*) FROM admins)
                AS total_admins,
            (SELECT COUNT(*) FROM provinces)
                AS total_provinces,
            (SELECT COUNT(*) FROM destinations)
                AS total_destinations,
            (SELECT COUNT(*) FROM accommodations)
                AS total_accommodations,
            (SELECT COUNT(*) FROM transports)
                AS total_transports,
            (SELECT COUNT(*) FROM itineraries)
                AS total_itineraries,
            (SELECT COUNT(*) FROM accommodations
                WHERE status_ketersediaan = 1)
                AS available_accommodations,
            (SELECT COUNT(*) FROM accommodations
                WHERE status_ketersediaan = 0)
                AS unavailable_accommodations'
    );

    $statistics = $stmt->fetch(PDO::FETCH_ASSOC);

    if ($statistics === false) {
        throw new RuntimeException(
            'Statistik tidak dapat diambil.'
        );
    }

    foreach ($statistics as $key => $value) {
        $statistics[$key] = (int) $value;
    }

    dashboardResponse(
        'success',
        'Statistik dashboard berhasil diambil.',
        200,
        [
            'admin' => [
                'id' => (int) $admin['id'],
                'name' => $admin['name'],
                'email' => $admin['email'],
                'role' => 'admin',
                'admin_level' => (int) $admin['admin_level']
            ],
            'statistics' => $statistics
        ]
    );

} catch (Throwable $e) {
    error_log(
        'Admin dashboard error: ' . $e->getMessage()
    );

    dashboardResponse(
        'error',
        'Gagal mengambil statistik dashboard.',
        500
    );
}