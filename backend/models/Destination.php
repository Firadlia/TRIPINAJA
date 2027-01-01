<?php

declare(strict_types=1);

class Destination
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    // ==========================================
    // MENGAMBIL DAN MEMFILTER DESTINASI
    // ==========================================

    public function getAll(array $filters = []): array
    {
        $sql = "
            SELECT
                d.destinasi_id,
                d.province_id,
                d.name,
                d.lokasi,
                d.deskripsi,
                d.harga,
                d.rating,
                p.name AS province_name
            FROM destinations d
            LEFT JOIN provinces p
                ON d.province_id = p.province_id
            WHERE 1 = 1
        ";

        $params = [];

        // Pencarian nama dan lokasi
        if (isset($filters['search'])
            && $filters['search'] !== '') {

            $sql .= "
                AND (
                    d.name LIKE :search_name
                    OR d.lokasi LIKE :search_location
                )
            ";

            $keyword = '%' . $filters['search'] . '%';

            $params[':search_name'] = $keyword;
            $params[':search_location'] = $keyword;
        }

        // Filter berdasarkan provinsi
        if (isset($filters['province_id'])) {

            $sql .= "
                AND d.province_id = :province_id
            ";

            $params[':province_id'] =
                $filters['province_id'];
        }

        // Filter harga minimum
        if (isset($filters['min_price'])) {

            $sql .= "
                AND d.harga >= :min_price
            ";

            $params[':min_price'] =
                $filters['min_price'];
        }

        // Filter harga maksimum
        if (isset($filters['max_price'])) {

            $sql .= "
                AND d.harga <= :max_price
            ";

            $params[':max_price'] =
                $filters['max_price'];
        }

        // Filter rating minimum
        if (isset($filters['min_rating'])) {

            $sql .= "
                AND d.rating >= :min_rating
            ";

            $params[':min_rating'] =
                $filters['min_rating'];
        }

        // Pilihan pengurutan yang diizinkan
        $sortOptions = [
            'name_asc' => 'd.name ASC',
            'name_desc' => 'd.name DESC',
            'price_asc' => 'd.harga ASC',
            'price_desc' => 'd.harga DESC',
            'rating_asc' => 'd.rating ASC',
            'rating_desc' => 'd.rating DESC'
        ];

        $sort = $filters['sort'] ?? 'name_asc';

        $orderBy = $sortOptions[$sort]
            ?? $sortOptions['name_asc'];

        $sql .= "
            ORDER BY $orderBy, d.destinasi_id ASC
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

    // ==========================================
    // MENGAMBIL DETAIL DESTINASI
    // ==========================================

    public function getById(int $id): ?array
    {
        $sql = "
            SELECT
                d.destinasi_id,
                d.province_id,
                d.name,
                d.lokasi,
                d.deskripsi,
                d.harga,
                d.rating,
                p.name AS province_name
            FROM destinations d
            LEFT JOIN provinces p
                ON d.province_id = p.province_id
            WHERE d.destinasi_id = :id
            LIMIT 1
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->bindValue(
            ':id',
            $id,
            PDO::PARAM_INT
        );

        $stmt->execute();

        $result = $stmt->fetch(PDO::FETCH_ASSOC);

        return $result !== false
            ? $result
            : null;
    }
}
