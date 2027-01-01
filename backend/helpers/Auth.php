<?php
declare(strict_types=1);

require_once __DIR__ . '/response.php';

class Auth
{
    // Masa berlaku token: 24 jam
    public const TOKEN_LIFETIME = 86400;

    // Membuat token autentikasi baru
    public static function createToken(
        PDO $pdo,
        int $userId
    ): array {

        // Membuat token acak 256-bit
        $token = bin2hex(random_bytes(32));

        // Membuat hash SHA-256
        $tokenHash = hash('sha256', $token);

        // Menyimpan hash token ke database
        $stmt = $pdo->prepare(
            'INSERT INTO auth_tokens (
                user_id,
                token_hash,
                created_at,
                expires_at
            ) VALUES (
                :user_id,
                :token_hash,
                UTC_TIMESTAMP(),
                DATE_ADD(
                    UTC_TIMESTAMP(),
                    INTERVAL 24 HOUR
                )
            )'
        );

        $stmt->execute([
            ':user_id' => $userId,
            ':token_hash' => $tokenHash
        ]);

        // Token asli hanya dikirim kepada client
        return [
            'access_token' => $token,
            'token_type' => 'Bearer',
            'expires_in' => self::TOKEN_LIFETIME
        ];
    }

    // Mengambil Bearer Token dari HTTP header
    public static function getBearerToken(): ?string
    {
        $header = $_SERVER['HTTP_AUTHORIZATION']
            ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
            ?? '';

        // Alternatif pembacaan HTTP header
        if ($header === ''
            && function_exists('getallheaders')) {

            foreach (getallheaders() as $key => $value) {

                if (strcasecmp($key, 'Authorization') === 0) {

                    $header = $value;
                    break;
                }
            }
        }

        // Memvalidasi format Bearer Token
        if (!preg_match(
            '/^Bearer[ \t]+([a-f0-9]{64})$/iD',
            trim($header),
            $matches
        )) {
            return null;
        }

        return $matches[1];
    }

    // Memvalidasi token dan mengambil profil pengguna
    public static function authenticate(
        PDO $pdo
    ): ?array {

        $token = self::getBearerToken();

        if ($token === null) {
            return null;
        }

        $tokenHash = hash('sha256', $token);

        $stmt = $pdo->prepare(
            'SELECT
                u.id,
                u.name,
                u.email,
                t.user_id AS traveler_id,
                t.account_type,
                a.user_id AS admin_id,
                a.admin_level
             FROM auth_tokens AS at
             INNER JOIN users AS u
                ON at.user_id = u.id
             LEFT JOIN travelers AS t
                ON u.id = t.user_id
             LEFT JOIN admins AS a
                ON u.id = a.user_id
             WHERE at.token_hash = :token_hash
                AND at.revoked_at IS NULL
                AND at.expires_at > UTC_TIMESTAMP()
             LIMIT 1'
        );

        $stmt->execute([
            ':token_hash' => $tokenHash
        ]);

        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($user === false) {
            return null;
        }

        $isTraveler = $user['traveler_id'] !== null;
        $isAdmin = $user['admin_id'] !== null;

        // Menolak akun tanpa role atau dengan dua role
        if ($isTraveler === $isAdmin) {
            return null;
        }

        return [
            'id' => (int) $user['id'],
            'name' => $user['name'],
            'email' => $user['email'],
            'role' => $isTraveler
                ? 'traveler'
                : 'admin',
            'account_type' => $user['account_type'],
            'admin_level' => $isAdmin
                ? (int) $user['admin_level']
                : null
        ];
    }

    // Memastikan pengguna telah terautentikasi
    public static function requireAuth(
        PDO $pdo
    ): array {

        $user = self::authenticate($pdo);

        if ($user === null) {

            header('WWW-Authenticate: Bearer');

            Response::error(
                'Token tidak valid atau telah kedaluwarsa',
                401
            );

            exit;
        }

        return $user;
    }

    // Memastikan pengguna memiliki role traveler
    public static function requireTraveler(
        PDO $pdo
    ): array {

        $user = self::requireAuth($pdo);

        if ($user['role'] !== 'traveler') {

            Response::error(
                'Akses hanya diizinkan untuk traveler',
                403
            );

            exit;
        }

        return $user;
    }

    // Memastikan pengguna memiliki role admin
    public static function requireAdmin(
        PDO $pdo
    ): array {

        $user = self::requireAuth($pdo);

        if ($user['role'] !== 'admin') {

            Response::error(
                'Akses hanya diizinkan untuk admin',
                403
            );

            exit;
        }

        return $user;
    }

    // Mencabut token ketika pengguna logout
    public static function revokeToken(
        PDO $pdo
    ): bool {

        $token = self::getBearerToken();

        if ($token === null) {
            return false;
        }

        $tokenHash = hash('sha256', $token);

        $stmt = $pdo->prepare(
            'UPDATE auth_tokens
             SET revoked_at = UTC_TIMESTAMP()
             WHERE token_hash = :token_hash
                AND revoked_at IS NULL'
        );

        $stmt->execute([
            ':token_hash' => $tokenHash
        ]);

        return $stmt->rowCount() > 0;
    }
}
