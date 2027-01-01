<?php

declare(strict_types=1);

require_once __DIR__ . '/../models/Destination.php';
require_once __DIR__ . '/../helpers/response.php';

class DestinationController
{
    private Destination $destination;

    public function __construct(PDO $pdo)
    {
        $this->destination = new Destination($pdo);
    }

    // ==========================================
    // DAFTAR DAN FILTER DESTINASI
    // ==========================================

    public function index(array $filters = []): void
    {
        try {

            $data = $this->destination->getAll(
                $filters
            );

            Response::success(
                'Data destinasi berhasil diambil',
                $data
            );

        } catch (Throwable $e) {

            error_log(
                'Destination list error: '
                . $e->getMessage()
            );

            Response::error(
                'Gagal mengambil data destinasi',
                500
            );
        }
    }

    // ==========================================
    // DETAIL DESTINASI
    // ==========================================

    public function show(int $id): void
    {
        if ($id <= 0) {

            Response::error(
                'ID destinasi tidak valid',
                400
            );

            return;
        }

        try {

            $data = $this->destination->getById($id);

            if ($data === null) {

                Response::error(
                    'Destinasi tidak ditemukan',
                    404
                );

                return;
            }

            Response::success(
                'Detail destinasi berhasil diambil',
                $data
            );

        } catch (Throwable $e) {

            error_log(
                'Destination detail error: '
                . $e->getMessage()
            );

            Response::error(
                'Gagal mengambil detail destinasi',
                500
            );
        }
    }
}
