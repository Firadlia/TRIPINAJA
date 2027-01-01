<?php
declare(strict_types=1);

class ItineraryDestination
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    // Memastikan hari perjalanan milik traveler
    private function requireOwnedDay(
        int $dayId,
        int $travelerId
    ): int {

        $sql = "
            SELECT i.itinerary_id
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

        $itineraryId = $stmt->fetchColumn();

        if ($itineraryId === false) {
            throw new OutOfBoundsException(
                'Hari perjalanan tidak ditemukan'
            );
        }

        return (int) $itineraryId;
    }

    // Memastikan destinasi tersedia
    private function requireDestination(
        int $destinationId
    ): void {

        $sql = "
            SELECT destinasi_id
            FROM destinations
            WHERE destinasi_id = :destinasi_id
            FOR UPDATE
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'destinasi_id' => $destinationId
        ]);

        if ($stmt->fetchColumn() === false) {
            throw new OutOfBoundsException(
                'Destinasi wisata tidak ditemukan'
            );
        }
    }

    // Memeriksa apakah destinasi sudah ditambahkan
    private function destinationExists(
        int $dayId,
        int $destinationId
    ): bool {

        $sql = "
            SELECT 1
            FROM itinerary_day_destinations
            WHERE day_id = :day_id
              AND destinasi_id = :destinasi_id
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            'day_id' => $dayId,
            'destinasi_id' => $destinationId
        ]);

        return $stmt->fetchColumn() !== false;
    }

    // Validasi ID
    private function validateIds(
        int $travelerId,
        int $dayId,
        int $destinationId
    ): void {

        if ($travelerId <= 0) {
            throw new InvalidArgumentException(
                'ID traveler tidak valid'
            );
        }

        if ($dayId <= 0) {
            throw new InvalidArgumentException(
                'ID hari perjalanan tidak valid'
            );
        }

        if ($destinationId <= 0) {
            throw new InvalidArgumentException(
                'ID destinasi tidak valid'
            );
        }
    }

    // Menghitung ulang total biaya itinerary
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
                    WHERE id.itinerary_id = :destination_itinerary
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
                    WHERE id.itinerary_id = :accommodation_itinerary
                ), 0)

                +

                COALESCE((
                    SELECT SUM(t.harga)
                    FROM itinerary_days id
                    INNER JOIN itinerary_day_transports idt
                        ON idt.day_id = id.day_id
                    INNER JOIN transports t
                        ON t.transport_id = idt.transport_id
                    WHERE id.itinerary_id = :transport_itinerary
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

        $sqlUpdate = "
            UPDATE itineraries
            SET total_biaya = :total_biaya
            WHERE itinerary_id = :itinerary_id
        ";

        $stmtUpdate = $this->pdo->prepare($sqlUpdate);

        $stmtUpdate->execute([
            'total_biaya' => $totalCost,
            'itinerary_id' => $itineraryId
        ]);

        return $totalCost;
    }

    // Menambahkan destinasi ke hari perjalanan
    public function addDestination(
        int $travelerId,
        int $dayId,
        int $destinationId
    ): array {

        $this->validateIds(
            $travelerId,
            $dayId,
            $destinationId
        );

        $this->pdo->beginTransaction();

        try {

            // Memastikan kepemilikan itinerary
            $itineraryId = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            // Memastikan destinasi tersedia
            $this->requireDestination(
                $destinationId
            );

            // Mencegah duplikasi destinasi
            if ($this->destinationExists(
                $dayId,
                $destinationId
            )) {
                throw new DomainException(
                    'Destinasi sudah ditambahkan pada hari ini'
                );
            }

            // Menyimpan relasi hari dan destinasi
            $sql = "
                INSERT INTO itinerary_day_destinations (
                    day_id,
                    destinasi_id
                )
                VALUES (
                    :day_id,
                    :destinasi_id
                )
            ";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                'day_id' => $dayId,
                'destinasi_id' => $destinationId
            ]);

            // Memperbarui total biaya
            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'destinasi_id' => $destinationId,
                'total_biaya' => $totalCost
            ];

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    // Menghapus destinasi dari hari perjalanan
    public function removeDestination(
        int $travelerId,
        int $dayId,
        int $destinationId
    ): array {

        $this->validateIds(
            $travelerId,
            $dayId,
            $destinationId
        );

        $this->pdo->beginTransaction();

        try {

            // Memastikan kepemilikan itinerary
            $itineraryId = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            // Menghapus relasi destinasi
            $sql = "
                DELETE FROM itinerary_day_destinations
                WHERE day_id = :day_id
                  AND destinasi_id = :destinasi_id
            ";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                'day_id' => $dayId,
                'destinasi_id' => $destinationId
            ]);

            if ($stmt->rowCount() === 0) {
                throw new OutOfBoundsException(
                    'Destinasi tidak ditemukan pada hari ini'
                );
            }

            // Menghitung ulang total biaya
            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'destinasi_id' => $destinationId,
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
