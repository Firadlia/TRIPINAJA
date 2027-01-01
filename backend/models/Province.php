<?php

declare(strict_types=1);

class Province
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    // Mengambil seluruh data provinsi
    public function getAll(): array
    {
        $sql = "
            SELECT
                province_id,
                name,
                deskripsi
            FROM provinces
            ORDER BY name ASC
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute();

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    // Mengambil provinsi berdasarkan ID
    public function getById(int $id): ?array
    {
        $sql = "
            SELECT
                province_id,
                name,
                deskripsi
            FROM provinces
            WHERE province_id = :id
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->bindValue(
            ':id',
            $id,
            PDO::PARAM_INT
        );

        $stmt->execute();

        $result = $stmt->fetch(PDO::FETCH_ASSOC);

        return $result !== false ? $result : null;
    }
}
