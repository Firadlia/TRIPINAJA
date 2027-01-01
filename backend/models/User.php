<?php

declare(strict_types=1);

class User
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findByEmail(string $email): ?array
    {
        $sql = "
            SELECT id, name, email, password
            FROM users
            WHERE email = :email
            LIMIT 1
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            ':email' => $email
        ]);

        $result = $stmt->fetch();

        return $result !== false ? $result : null;
    }

    public function registerTraveler(
        string $name,
        string $email,
        string $password
    ): int {
        $passwordHash = password_hash(
            $password,
            PASSWORD_DEFAULT
        );

        $this->pdo->beginTransaction();

        try {
            $sqlUser = "
                INSERT INTO users (
                    name,
                    email,
                    password
                ) VALUES (
                    :name,
                    :email,
                    :password
                )
            ";

            $stmtUser = $this->pdo->prepare($sqlUser);

            $stmtUser->execute([
                ':name' => $name,
                ':email' => $email,
                ':password' => $passwordHash
            ]);

            $userId = (int) $this->pdo->lastInsertId();

            $sqlTraveler = "
                INSERT INTO travelers (
                    user_id
                ) VALUES (
                    :user_id
                )
            ";

            $stmtTraveler = $this->pdo->prepare(
                $sqlTraveler
            );

            $stmtTraveler->execute([
                ':user_id' => $userId
            ]);

            $this->pdo->commit();

            return $userId;

        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }
}
