<?php

declare(strict_types=1);

class Accommodation
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function getAll(
        ?string $search = null,
        ?int $provinceId = null,
        ?bool $availableOnly = null
    ): array {
        $sql = "
            SELECT
                accommodation_id,
                province_id,
                name,
                lokasi,
                harga_per_malam,
                rating,
                status_ketersediaan
            FROM accommodations
            WHERE 1 = 1
        ";

        $params = [];

        if ($search !== null) {
            $search = trim($search);

            if (mb_strlen($search) > 150) {
                throw new InvalidArgumentException(
                    'Kata pencarian maksimal 150 karakter.'
                );
            }

            if ($search !== '') {
                $sql .= "
                    AND (
                        name LIKE :search_name
                        OR lokasi LIKE :search_location
                    )
                ";

                $params[':search_name'] =
                    '%' . $search . '%';

                $params[':search_location'] =
                    '%' . $search . '%';
            }
        }

        if ($provinceId !== null) {
            if ($provinceId <= 0) {
                throw new InvalidArgumentException(
                    'ID provinsi tidak valid.'
                );
            }

            $sql .= "
                AND province_id = :province_id
            ";

            $params[':province_id'] = $provinceId;
        }

        if ($availableOnly === true) {
            $sql .= "
                AND status_ketersediaan = 1
            ";
        }

        $sql .= "
            ORDER BY
                status_ketersediaan DESC,
                name ASC,
                accommodation_id ASC
        ";

        $stmt = $this->pdo->prepare($sql);

        foreach ($params as $key => $value) {
            $stmt->bindValue(
                $key,
                $value,
                is_int($value)
                    ? PDO::PARAM_INT
                    : PDO::PARAM_STR
            );
        }

        $stmt->execute();

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getById(
        int $accommodationId
    ): ?array {
        if ($accommodationId <= 0) {
            throw new InvalidArgumentException(
                'ID akomodasi tidak valid.'
            );
        }

        $sql = "
            SELECT
                accommodation_id,
                province_id,
                name,
                lokasi,
                harga_per_malam,
                rating,
                status_ketersediaan
            FROM accommodations
            WHERE accommodation_id = :accommodation_id
            LIMIT 1
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->bindValue(
            ':accommodation_id',
            $accommodationId,
            PDO::PARAM_INT
        );

        $stmt->execute();

        $result = $stmt->fetch(PDO::FETCH_ASSOC);

        return $result === false ? null : $result;
    }
}
