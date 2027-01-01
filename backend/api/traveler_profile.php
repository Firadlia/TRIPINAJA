<?php

declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/Auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function profileResponse(
    string $status,
    string $message,
    int $code,
    ?array $data = null
): void {
    http_response_code($code);

    $result = [
        'status' => $status,
        'message' => $message
    ];

    if ($data !== null) {
        $result['data'] = $data;
    }

    echo json_encode(
        $result,
        JSON_UNESCAPED_UNICODE
    );

    exit;
}

function getTravelerProfile(PDO $pdo, int $id): array
{
    $stmt = $pdo->prepare(
        'SELECT u.id, u.name, u.email,
                t.account_type, t.preference, t.budget
         FROM users u
         INNER JOIN travelers t ON u.id = t.user_id
         WHERE u.id = :id'
    );

    $stmt->execute([':id' => $id]);

    $profile = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$profile) {
        profileResponse(
            'error',
            'Profil tidak ditemukan.',
            404
        );
    }

    $profile['id'] = (int) $profile['id'];
    $profile['role'] = 'traveler';
    $profile['admin_level'] = null;

    return $profile;
}

$pdo = null;

try {
    $method = $_SERVER['REQUEST_METHOD'];

    if (!in_array($method, ['GET', 'PUT', 'PATCH'], true)) {
        header('Allow: GET, PUT, PATCH');

        profileResponse(
            'error',
            'Method tidak diizinkan.',
            405
        );
    }

    $pdo = getConnection();

    $user = Auth::requireTraveler($pdo);

    $userId = (int) $user['id'];

    // ==========================================
    // GET PROFILE
    // ==========================================

    if ($method === 'GET') {
        profileResponse(
            'success',
            'Profil berhasil diambil.',
            200,
            getTravelerProfile($pdo, $userId)
        );
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (!is_array($input)) {
        profileResponse(
            'error',
            'Format request tidak valid.',
            400
        );
    }

    // ==========================================
    // UPDATE PROFILE
    // ==========================================

    if ($method === 'PUT') {

        if (
            !is_string($input['name'] ?? null) ||
            !is_string($input['email'] ?? null) ||
            !is_string($input['preference'] ?? '')
        ) {
            profileResponse(
                'error',
                'Format data profil tidak valid.',
                422
            );
        }

        $name = trim($input['name']);
        $email = strtolower(trim($input['email']));
        $preference = trim($input['preference'] ?? '');

        if ($name === '' || mb_strlen($name) > 100) {
            profileResponse(
                'error',
                'Nama wajib diisi, maksimal 100 karakter.',
                422
            );
        }

        if (
            !filter_var($email, FILTER_VALIDATE_EMAIL) ||
            strlen($email) > 255
        ) {
            profileResponse(
                'error',
                'Email tidak valid.',
                422
            );
        }

        if (mb_strlen($preference) > 255) {
            profileResponse(
                'error',
                'Preferensi maksimal 255 karakter.',
                422
            );
        }

        $pdo->beginTransaction();

        $stmt = $pdo->prepare(
            'UPDATE users
             SET name = :name, email = :email
             WHERE id = :id'
        );

        $stmt->execute([
            ':name' => $name,
            ':email' => $email,
            ':id' => $userId
        ]);

        $stmt = $pdo->prepare(
            'UPDATE travelers
             SET preference = :preference
             WHERE user_id = :id'
        );

        $stmt->execute([
            ':preference' => $preference === ''
                ? null
                : $preference,
            ':id' => $userId
        ]);

        $pdo->commit();

        profileResponse(
            'success',
            'Profil berhasil diperbarui.',
            200,
            getTravelerProfile($pdo, $userId)
        );
    }

    // ==========================================
    // CHANGE PASSWORD
    // ==========================================

    if ($method === 'PATCH') {

        $current = $input['current_password'] ?? null;
        $new = $input['new_password'] ?? null;
        $confirm = $input['confirm_password'] ?? null;

        if (
            !is_string($current) ||
            !is_string($new) ||
            !is_string($confirm)
        ) {
            profileResponse(
                'error',
                'Data password tidak valid.',
                422
            );
        }

        if (
            $current === '' ||
            strlen($new) < 8 ||
            strlen($new) > 72 ||
            strpos($new, "\0") !== false
        ) {
            profileResponse(
                'error',
                'Password baru harus 8 sampai 72 byte.',
                422
            );
        }

        if ($new !== $confirm) {
            profileResponse(
                'error',
                'Konfirmasi password tidak sesuai.',
                422
            );
        }

        $pdo->beginTransaction();

        $stmt = $pdo->prepare(
            'SELECT password FROM users
             WHERE id = :id FOR UPDATE'
        );

        $stmt->execute([':id' => $userId]);

        $hash = $stmt->fetchColumn();

        if (!$hash || !password_verify($current, $hash)) {

            $pdo->rollBack();

            profileResponse(
                'error',
                'Password lama tidak sesuai.',
                422
            );
        }

        if (password_verify($new, $hash)) {

            $pdo->rollBack();

            profileResponse(
                'error',
                'Password baru harus berbeda.',
                422
            );
        }

        $stmt = $pdo->prepare(
            'UPDATE users SET password = :password
             WHERE id = :id'
        );

        $stmt->execute([
            ':password' => password_hash(
                $new,
                PASSWORD_DEFAULT
            ),
            ':id' => $userId
        ]);

        // Mencabut seluruh token pengguna.

        $stmt = $pdo->prepare(
            'UPDATE auth_tokens
             SET revoked_at = UTC_TIMESTAMP()
             WHERE user_id = :id
             AND revoked_at IS NULL'
        );

        $stmt->execute([':id' => $userId]);

        $pdo->commit();

        profileResponse(
            'success',
            'Password berhasil diubah. Silakan login kembali.',
            200
        );
    }

} catch (PDOException $e) {

    if ($pdo !== null && $pdo->inTransaction()) {
        $pdo->rollBack();
    }

    if ((int) ($e->errorInfo[1] ?? 0) === 1062) {
        profileResponse(
            'error',
            'Email sudah digunakan oleh akun lain.',
            409
        );
    }

    error_log('Traveler profile database error.');

    profileResponse(
        'error',
        'Terjadi kesalahan database.',
        500
    );

} catch (Throwable $e) {

    if ($pdo !== null && $pdo->inTransaction()) {
        $pdo->rollBack();
    }

    error_log('Traveler profile processing error.');

    profileResponse(
        'error',
        'Profil belum dapat diproses.',
        500
    );
}
