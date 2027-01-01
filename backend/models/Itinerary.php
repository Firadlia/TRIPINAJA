<?php
declare(strict_types=1);

class Itinerary
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    // ==========================================
    // Mengambil seluruh itinerary milik traveler
    // ==========================================

    public function getByTraveler(int $travelerId): array
    {
        $sql = "
            SELECT
                itinerary_id,
                traveler_id,
                title,
                total_hari,
                total_biaya
            FROM itineraries
            WHERE traveler_id = :traveler_id
            ORDER BY itinerary_id DESC
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'traveler_id' => $travelerId
        ]);

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    // ==========================================
    // Mengambil detail itinerary milik traveler
    // ==========================================

    public function getById(
        int $itineraryId,
        int $travelerId
    ): ?array {

        // Mengambil itinerary berdasarkan kepemilikan
        $sql = "
            SELECT
                itinerary_id,
                traveler_id,
                title,
                total_hari,
                total_biaya
            FROM itineraries
            WHERE itinerary_id = :itinerary_id
              AND traveler_id = :traveler_id
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'itinerary_id' => $itineraryId,
            'traveler_id' => $travelerId
        ]);

        $itinerary = $stmt->fetch(PDO::FETCH_ASSOC);

        // Mengembalikan null jika itinerary tidak ditemukan
        // atau bukan milik traveler yang sedang login
        if ($itinerary === false) {
            return null;
        }

        // Mengambil rincian hari perjalanan
        $sqlDays = "
            SELECT
                day_id,
                itinerary_id,
                hari_ke,
                catatan,
                jumlah_malam,
                accommodation_id
            FROM itinerary_days
            WHERE itinerary_id = :itinerary_id
            ORDER BY hari_ke ASC
        ";

        $stmtDays = $this->pdo->prepare($sqlDays);

        $stmtDays->execute([
            'itinerary_id' => $itineraryId
        ]);

        $days = $stmtDays->fetchAll(PDO::FETCH_ASSOC);

        // ==========================================
        // V2: Mengambil destinasi wisata setiap hari
        // ==========================================

        $stmtDestinations = $this->pdo->prepare("
            SELECT
                d.destinasi_id,
                d.province_id,
                d.name,
                d.lokasi,
                d.deskripsi,
                d.harga,
                d.rating
            FROM itinerary_day_destinations idd
            INNER JOIN destinations d
                ON d.destinasi_id = idd.destinasi_id
            WHERE idd.day_id = :day_id
            ORDER BY d.name ASC, d.destinasi_id ASC
        ");

        // ==========================================
        // V2: Mengambil akomodasi setiap hari
        // ==========================================

        $stmtAccommodation = $this->pdo->prepare("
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
        ");

        // ==========================================
        // V2: Mengambil transportasi setiap hari
        // ==========================================

        $stmtTransports = $this->pdo->prepare("
            SELECT
                t.transport_id,
                t.province_id,
                t.jenis,
                t.provider,
                t.harga
            FROM itinerary_day_transports idt
            INNER JOIN transports t
                ON t.transport_id = idt.transport_id
            WHERE idt.day_id = :day_id
            ORDER BY t.jenis ASC, t.transport_id ASC
        ");

        // ==========================================
        // V2: Melengkapi rincian setiap hari
        // ==========================================

        foreach ($days as $index => $day) {

            $dayId = (int) $day['day_id'];

            // Mengambil daftar destinasi wisata
            $stmtDestinations->execute([
                'day_id' => $dayId
            ]);

            $days[$index]['destinations'] =
                $stmtDestinations->fetchAll(
                    PDO::FETCH_ASSOC
                );

            // Nilai default jika belum memilih akomodasi
            $days[$index]['accommodation'] = null;

            // Mengambil detail akomodasi jika tersedia
            if ($day['accommodation_id'] !== null) {

                $stmtAccommodation->execute([
                    'accommodation_id' =>
                        (int) $day['accommodation_id']
                ]);

                $accommodation =
                    $stmtAccommodation->fetch(
                        PDO::FETCH_ASSOC
                    );

                if ($accommodation !== false) {

                    $days[$index]['accommodation'] =
                        $accommodation;
                }

                $stmtAccommodation->closeCursor();
            }

            // Mengambil daftar transportasi
            $stmtTransports->execute([
                'day_id' => $dayId
            ]);

            $days[$index]['transports'] =
                $stmtTransports->fetchAll(
                    PDO::FETCH_ASSOC
                );
        }

        // Menggabungkan itinerary dengan seluruh rincian hari
        $itinerary['days'] = $days;

        return $itinerary;
    }

    // ==========================================
    // Membuat itinerary dan rincian hari
    // ==========================================

    public function create(
        int $travelerId,
        string $title,
        int $totalHari
    ): array {

        $title = trim($title);

        // Validasi ID traveler
        if ($travelerId <= 0) {
            throw new InvalidArgumentException(
                'ID traveler tidak valid'
            );
        }

        // Validasi judul itinerary
        if ($title === '' || mb_strlen($title) > 150) {
            throw new InvalidArgumentException(
                'Judul wajib diisi dan maksimal 150 karakter'
            );
        }

        // Validasi durasi perjalanan
        if ($totalHari < 1 || $totalHari > 30) {
            throw new InvalidArgumentException(
                'Durasi perjalanan harus antara 1 sampai 30 hari'
            );
        }

        // Memulai transaksi database
        $this->pdo->beginTransaction();

        try {

            // Membuat data itinerary utama
            $sql = "
                INSERT INTO itineraries (
                    traveler_id,
                    title,
                    total_hari,
                    total_biaya
                )
                VALUES (
                    :traveler_id,
                    :title,
                    :total_hari,
                    0.00
                )
            ";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                'traveler_id' => $travelerId,
                'title' => $title,
                'total_hari' => $totalHari
            ]);

            // Mengambil ID itinerary yang baru dibuat
            $itineraryId =
                (int) $this->pdo->lastInsertId();

            // Menyiapkan rincian hari perjalanan
            $sqlDay = "
                INSERT INTO itinerary_days (
                    itinerary_id,
                    hari_ke,
                    catatan,
                    jumlah_malam,
                    accommodation_id
                )
                VALUES (
                    :itinerary_id,
                    :hari_ke,
                    NULL,
                    0,
                    NULL
                )
            ";

            $stmtDay = $this->pdo->prepare($sqlDay);

            // Membuat hari perjalanan secara otomatis
            for ($hari = 1; $hari <= $totalHari; $hari++) {

                $stmtDay->execute([
                    'itinerary_id' => $itineraryId,
                    'hari_ke' => $hari
                ]);
            }

            // Mengambil detail itinerary yang baru dibuat
            $result = $this->getById(
                $itineraryId,
                $travelerId
            );

            if ($result === null) {
                throw new RuntimeException(
                    'Gagal mengambil itinerary yang dibuat'
                );
            }

            // Menyimpan seluruh perubahan
            $this->pdo->commit();

            return $result;

        } catch (Throwable $e) {

            // Membatalkan perubahan jika terjadi kegagalan
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }
}
