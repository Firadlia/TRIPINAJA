<?php

declare(strict_types=1);

class Transport
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function getAll(
        ?string $search = null,
        ?int $provinceId = null,
        ?string $jenis = null
    ): array {
        $sql = "
            SELECT
                transport_id,
                province_id,
                jenis,
                provider,
                harga
            FROM transports
            WHERE 1 = 1
        ";

        $params = [];

        if ($search !== null) {
            $search = trim($search);

            if (mb_strlen($search, 'UTF-8') > 150) {
                throw new InvalidArgumentException(
                    'Kata pencarian maksimal 150 karakter.'
                );
            }

            if ($search !== '') {
                $sql .= "
                    AND (
                        jenis LIKE :search_jenis
                        OR provider LIKE :search_provider
                    )
                ";

                $params[':search_jenis'] = '%' . $search . '%';
                $params[':search_provider'] = '%' . $search . '%';
            }
        }

        if ($provinceId !== null) {
            if ($provinceId < 1 || $provinceId > 2147483647) {
                throw new InvalidArgumentException(
                    'ID provinsi tidak valid.'
                );
            }

            $sql .= " AND province_id = :province_id ";

            $params[':province_id'] = $provinceId;
        }

        if ($jenis !== null) {
            $jenis = trim($jenis);

            if (mb_strlen($jenis, 'UTF-8') > 100) {
                throw new InvalidArgumentException(
                    'Jenis transportasi maksimal 100 karakter.'
                );
            }

            if ($jenis !== '') {
                $sql .= " AND jenis = :jenis ";

                $params[':jenis'] = $jenis;
            }
        }

        $sql .= "
            ORDER BY
                jenis ASC,
                provider ASC,
                transport_id ASC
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

    public function getById(int $transportId): ?array
    {
        if ($transportId < 1 || $transportId > 2147483647) {
            throw new InvalidArgumentException(
                'ID transportasi tidak valid.'
            );
        }

        $sql = "
            SELECT
                transport_id,
                province_id,
                jenis,
                provider,
                harga
            FROM transports
            WHERE transport_id = :transport_id
            LIMIT 1
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->bindValue(
            ':transport_id',
            $transportId,
            PDO::PARAM_INT
        );

        $stmt->execute();

        $transport = $stmt->fetch(PDO::FETCH_ASSOC);

        return $transport === false
            ? null
            : $transport;
    }
}