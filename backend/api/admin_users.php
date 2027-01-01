<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function adminUsersResponse(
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

        adminUsersResponse(
            'error',
            'Method tidak diizinkan.',
            405
        );
    }

    $pdo = getConnection();

    Auth::requireAdmin($pdo);

    $stmt = $pdo->query(
        "SELECT
            u.id,
            u.name,
            u.email,
            CASE
                WHEN a.user_id IS NOT NULL
                     AND t.user_id IS NOT NULL
                    THEN 'conflict'
                WHEN a.user_id IS NOT NULL
                    THEN 'admin'
                WHEN t.user_id IS NOT NULL
                    THEN 'traveler'
                ELSE 'unknown'
            END AS role,
            t.account_type,
            a.admin_level,
            CASE
                WHEN t.user_id IS NOT NULL THEN (
                    SELECT COUNT(*)
                    FROM itineraries i
                    WHERE i.traveler_id = u.id
                )
                ELSE 0
            END AS total_itineraries
        FROM users u
        LEFT JOIN travelers t
            ON t.user_id = u.id
        LEFT JOIN admins a
            ON a.user_id = u.id
        ORDER BY u.id ASC"
    );

    $users = $stmt->fetchAll(PDO::FETCH_ASSOC);

    $statistics = [
        'total_users' => count($users),
        'total_travelers' => 0,
        'total_admins' => 0,
        'total_other' => 0
    ];

    foreach ($users as &$user) {
        $user['id'] = (int) $user['id'];

        $user['admin_level'] =
            $user['admin_level'] !== null
                ? (int) $user['admin_level']
                : null;

        $user['total_itineraries'] =
            (int) $user['total_itineraries'];

        if ($user['role'] === 'traveler') {
            $statistics['total_travelers']++;
        } elseif ($user['role'] === 'admin') {
            $statistics['total_admins']++;
        } else {
            $statistics['total_other']++;
        }
    }

    unset($user);

    adminUsersResponse(
        'success',
        'Data pengguna berhasil diambil.',
        200,
        [
            'users' => $users,
            'statistics' => $statistics
        ]
    );

} catch (Throwable $e) {
    error_log(
        'Admin users error: ' . $e->getMessage()
    );

    adminUsersResponse(
        'error',
        'Gagal mengambil data pengguna.',
        500
    );
}