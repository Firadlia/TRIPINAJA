<?php
declare(strict_types=1);

class ItineraryAccommodation
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    // Memvalidasi ID
    private function validateId(
        int $id,
        string $field
    ): void {

        if ($id <= 0 || $id > 2147483647) {
            throw new InvalidArgumentException(
                $field . ' tidak valid'
            );
        }
    }

    // Memastikan hari perjalanan milik traveler
    private function requireOwnedDay(
        int $dayId,
        int $travelerId
    ): array {

        $sql = "
            SELECT
                i.itinerary_id,
                i.total_hari,
                id.day_id,
                id.hari_ke,
                id.accommodation_id,
                id.jumlah_malam
            FROM itineraries i
            INNER JOIN itinerary_days id
                ON id.itinerary_id = i.itinerary_id
            WHERE id.day_id = :day_id
              AND i.traveler_id = :traveler_id
            FOR UPDATE
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'day_id' => $dayId,
            'traveler_id' => $travelerId
        ]);

        $day = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($day === false) {
            throw new OutOfBoundsException(
                'Hari perjalanan tidak ditemukan'
            );
        }

        return $day;
    }

    // Memastikan akomodasi ditemukan dan tersedia
    private function requireAvailableAccommodation(
        int $accommodationId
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
            WHERE accommodation_id = :accommodation_id
            FOR UPDATE
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'accommodation_id' => $accommodationId
        ]);

        $accommodation = $stmt->fetch(
            PDO::FETCH_ASSOC
        );

        if ($accommodation === false) {
            throw new OutOfBoundsException(
                'Akomodasi tidak ditemukan'
            );
        }

        if (
            (int) $accommodation['status_ketersediaan']
            !== 1
        ) {
            throw new DomainException(
                'Akomodasi sedang tidak tersedia'
            );
        }

        return $accommodation;
    }

    // Memvalidasi jumlah malam dan periode menginap
    private function validateNightAllocation(
        array $day,
        int $jumlahMalam
    ): void {

        $totalHari = (int) $day['total_hari'];
        $hariKe = (int) $day['hari_ke'];
        $dayId = (int) $day['day_id'];
        $itineraryId = (int) $day['itinerary_id'];

        if ($jumlahMalam < 1) {
            throw new InvalidArgumentException(
                'Jumlah malam minimal 1'
            );
        }

        $remainingNights = $totalHari - $hariKe;

        if ($jumlahMalam > $remainingNights) {
            throw new InvalidArgumentException(
                'Jumlah malam melebihi sisa durasi perjalanan'
            );
        }

        // Mengambil penginapan pada hari lainnya
        $sql = "
            SELECT
                day_id,
                hari_ke,
                jumlah_malam
            FROM itinerary_days
            WHERE itinerary_id = :itinerary_id
              AND day_id <> :day_id
              AND accommodation_id IS NOT NULL
              AND jumlah_malam > 0
            FOR UPDATE
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'itinerary_id' => $itineraryId,
            'day_id' => $dayId
        ]);

        $otherDays = $stmt->fetchAll(
            PDO::FETCH_ASSOC
        );

        $totalNights = $jumlahMalam;

        // Periode menggunakan interval [start, end)
        $newStart = $hariKe;
        $newEnd = $hariKe + $jumlahMalam;

        foreach ($otherDays as $otherDay) {

            $otherStart = (int) $otherDay['hari_ke'];

            $otherNights =
                (int) $otherDay['jumlah_malam'];

            $otherEnd =
                $otherStart + $otherNights;

            $totalNights += $otherNights;

            // Mencegah periode menginap bertumpang tindih
            if (
                $newStart < $otherEnd &&
                $otherStart < $newEnd
            ) {
                throw new DomainException(
                    'Periode menginap bertumpang tindih '
                    . 'dengan akomodasi pada hari lain'
                );
            }
        }

        if ($totalNights > $totalHari - 1) {
            throw new DomainException(
                'Total malam melebihi durasi itinerary'
            );
        }
    }

    // Menghitung ulang seluruh komponen biaya
    private function recalculateTotalCost(
        int $itineraryId
    ): string {

        $sql = "
            SELECT
                COALESCE((
                    SELECT SUM(d.harga)
                    FROM itinerary_days id
                    INNER JOIN itinerary_day_destinations idd
                        ON idd.day_id = id.day_id
                    INNER JOIN destinations d
                        ON d.destinasi_id = idd.destinasi_id
                    WHERE id.itinerary_id =
                        :destination_itinerary
                ), 0)

                +

                COALESCE((
                    SELECT SUM(
                        a.harga_per_malam * id.jumlah_malam
                    )
                    FROM itinerary_days id
                    INNER JOIN accommodations a
                        ON a.accommodation_id =
                           id.accommodation_id
                    WHERE id.itinerary_id =
                        :accommodation_itinerary
                ), 0)

                +

                COALESCE((
                    SELECT SUM(t.harga)
                    FROM itinerary_days id
                    INNER JOIN itinerary_day_transports idt
                        ON idt.day_id = id.day_id
                    INNER JOIN transports t
                        ON t.transport_id = idt.transport_id
                    WHERE id.itinerary_id =
                        :transport_itinerary
                ), 0)

                AS total_biaya
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'destination_itinerary' => $itineraryId,
            'accommodation_itinerary' => $itineraryId,
            'transport_itinerary' => $itineraryId
        ]);

        $totalCost = (string) $stmt->fetchColumn();

        $stmtUpdate = $this->pdo->prepare("
            UPDATE itineraries
            SET total_biaya = :total_biaya
            WHERE itinerary_id = :itinerary_id
        ");

        $stmtUpdate->execute([
            'total_biaya' => $totalCost,
            'itinerary_id' => $itineraryId
        ]);

        return $totalCost;
    }

    // Memilih, mengganti, atau memperbarui akomodasi
    public function setAccommodation(
        int $travelerId,
        int $dayId,
        int $accommodationId,
        int $jumlahMalam
    ): array {

        $this->validateId(
            $travelerId,
            'ID traveler'
        );

        $this->validateId(
            $dayId,
            'ID hari perjalanan'
        );

        $this->validateId(
            $accommodationId,
            'ID akomodasi'
        );

        if ($jumlahMalam < 1 || $jumlahMalam > 29) {
            throw new InvalidArgumentException(
                'Jumlah malam harus antara 1 sampai 29'
            );
        }

        $this->pdo->beginTransaction();

        try {

            // Memastikan kepemilikan itinerary
            $day = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            $itineraryId =
                (int) $day['itinerary_id'];

            // Memastikan penginapan tersedia
            $accommodation =
                $this->requireAvailableAccommodation(
                    $accommodationId
                );

            // Memvalidasi alokasi malam
            $this->validateNightAllocation(
                $day,
                $jumlahMalam
            );

            // Menentukan jenis perubahan
            $action = 'updated';

            if ($day['accommodation_id'] === null) {
                $action = 'added';

            } elseif (
                (int) $day['accommodation_id']
                !== $accommodationId
            ) {
                $action = 'replaced';

            } elseif (
                (int) $day['jumlah_malam']
                === $jumlahMalam
            ) {
                $action = 'unchanged';
            }

            // Menyimpan akomodasi dan jumlah malam
            $stmt = $this->pdo->prepare("
                UPDATE itinerary_days
                SET
                    accommodation_id = :accommodation_id,
                    jumlah_malam = :jumlah_malam
                WHERE day_id = :day_id
            ");

            $stmt->execute([
                'accommodation_id' => $accommodationId,
                'jumlah_malam' => $jumlahMalam,
                'day_id' => $dayId
            ]);

            // Menghitung biaya penginapan dengan DECIMAL
            $stmtCost = $this->pdo->prepare("
                SELECT
                    CAST(
                        harga_per_malam * :jumlah_malam
                        AS DECIMAL(15,2)
                    )
                FROM accommodations
                WHERE accommodation_id = :accommodation_id
            ");

            $stmtCost->execute([
                'jumlah_malam' => $jumlahMalam,
                'accommodation_id' => $accommodationId
            ]);

            $accommodationCost =
                (string) $stmtCost->fetchColumn();

            // Memperbarui total biaya itinerary
            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'action' => $action,
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'accommodation_id' => $accommodationId,
                'jumlah_malam' => $jumlahMalam,
                'accommodation' => $accommodation,
                'biaya_akomodasi' => $accommodationCost,
                'total_biaya' => $totalCost
            ];

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    // Menghapus akomodasi dari hari perjalanan
    public function removeAccommodation(
        int $travelerId,
        int $dayId
    ): array {

        $this->validateId(
            $travelerId,
            'ID traveler'
        );

        $this->validateId(
            $dayId,
            'ID hari perjalanan'
        );

        $this->pdo->beginTransaction();

        try {

            // Memastikan kepemilikan itinerary
            $day = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            $itineraryId =
                (int) $day['itinerary_id'];

            if ($day['accommodation_id'] === null) {
                throw new OutOfBoundsException(
                    'Belum ada akomodasi pada hari ini'
                );
            }

            $removedAccommodationId =
                (int) $day['accommodation_id'];

            // Menghapus pilihan, bukan data master
            $stmt = $this->pdo->prepare("
                UPDATE itinerary_days
                SET
                    accommodation_id = NULL,
                    jumlah_malam = 0
                WHERE day_id = :day_id
            ");

            $stmt->execute([
                'day_id' => $dayId
            ]);

            // Menghitung ulang total biaya
            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'action' => 'removed',
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'removed_accommodation_id' =>
                    $removedAccommodationId,
                'accommodation_id' => null,
                'jumlah_malam' => 0,
                'accommodation' => null,
                'biaya_akomodasi' => '0.00',
                'total_biaya' => $totalCost
            ];

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }
}