<?php

declare(strict_types=1);

class ItineraryTransport
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    private function validateId(
        int $id,
        string $field
    ): void {
        if ($id < 1 || $id > 2147483647) {
            throw new InvalidArgumentException(
                $field . ' tidak valid.'
            );
        }
    }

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
            ':day_id' => $dayId,
            ':traveler_id' => $travelerId
        ]);

        $itineraryId = $stmt->fetchColumn();

        if ($itineraryId === false) {
            throw new OutOfBoundsException(
                'Hari perjalanan tidak ditemukan.'
            );
        }

        return (int) $itineraryId;
    }

    private function requireTransport(
        int $transportId
    ): array {
        $sql = "
            SELECT
                transport_id,
                province_id,
                jenis,
                provider,
                harga
            FROM transports
            WHERE transport_id = :transport_id
            FOR UPDATE
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            ':transport_id' => $transportId
        ]);

        $transport = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($transport === false) {
            throw new OutOfBoundsException(
                'Transportasi tidak ditemukan.'
            );
        }

        return $transport;
    }

    private function transportExists(
        int $dayId,
        int $transportId
    ): bool {
        $sql = "
            SELECT 1
            FROM itinerary_day_transports
            WHERE day_id = :day_id
              AND transport_id = :transport_id
            LIMIT 1
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            ':day_id' => $dayId,
            ':transport_id' => $transportId
        ]);

        return $stmt->fetchColumn() !== false;
    }

    private function recalculateTotalCost(
        int $itineraryId
    ): string {
        $sql = "
            SELECT
                COALESCE(
                    (
                        SELECT SUM(d.harga)
                        FROM itinerary_days id
                        INNER JOIN itinerary_day_destinations idd
                            ON idd.day_id = id.day_id
                        INNER JOIN destinations d
                            ON d.destinasi_id = idd.destinasi_id
                        WHERE id.itinerary_id = :destination_itinerary_id
                    ),
                    0
                )
                +
                COALESCE(
                    (
                        SELECT SUM(
                            a.harga_per_malam * id.jumlah_malam
                        )
                        FROM itinerary_days id
                        INNER JOIN accommodations a
                            ON a.accommodation_id = id.accommodation_id
                        WHERE id.itinerary_id = :accommodation_itinerary_id
                    ),
                    0
                )
                +
                COALESCE(
                    (
                        SELECT SUM(t.harga)
                        FROM itinerary_days id
                        INNER JOIN itinerary_day_transports idt
                            ON idt.day_id = id.day_id
                        INNER JOIN transports t
                            ON t.transport_id = idt.transport_id
                        WHERE id.itinerary_id = :transport_itinerary_id
                    ),
                    0
                )
                AS total_biaya
        ";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([
            ':destination_itinerary_id' => $itineraryId,
            ':accommodation_itinerary_id' => $itineraryId,
            ':transport_itinerary_id' => $itineraryId
        ]);

        $totalCost = $stmt->fetchColumn();

        if ($totalCost === false) {
            throw new RuntimeException(
                'Gagal menghitung total biaya itinerary.'
            );
        }

        $totalCost = (string) $totalCost;

        $updateSql = "
            UPDATE itineraries
            SET total_biaya = :total_biaya
            WHERE itinerary_id = :itinerary_id
        ";

        $updateStmt = $this->pdo->prepare($updateSql);

        $updateStmt->execute([
            ':total_biaya' => $totalCost,
            ':itinerary_id' => $itineraryId
        ]);

        return $totalCost;
    }

    public function addTransport(
        int $travelerId,
        int $dayId,
        int $transportId
    ): array {
        $this->validateId($travelerId, 'ID traveler');
        $this->validateId($dayId, 'ID hari perjalanan');
        $this->validateId($transportId, 'ID transportasi');

        $this->pdo->beginTransaction();

        try {
            $itineraryId = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            $transport = $this->requireTransport(
                $transportId
            );

            if (
                $this->transportExists(
                    $dayId,
                    $transportId
                )
            ) {
                throw new DomainException(
                    'Transportasi sudah ditambahkan pada hari ini.'
                );
            }

            $sql = "
                INSERT INTO itinerary_day_transports (
                    day_id,
                    transport_id
                )
                VALUES (
                    :day_id,
                    :transport_id
                )
            ";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                ':day_id' => $dayId,
                ':transport_id' => $transportId
            ]);

            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'action' => 'added',
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'transport_id' => $transportId,
                'transport' => $transport,
                'biaya_transportasi' => (string) $transport['harga'],
                'total_biaya' => $totalCost
            ];

        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    public function removeTransport(
        int $travelerId,
        int $dayId,
        int $transportId
    ): array {
        $this->validateId($travelerId, 'ID traveler');
        $this->validateId($dayId, 'ID hari perjalanan');
        $this->validateId($transportId, 'ID transportasi');

        $this->pdo->beginTransaction();

        try {
            $itineraryId = $this->requireOwnedDay(
                $dayId,
                $travelerId
            );

            $sql = "
                DELETE FROM itinerary_day_transports
                WHERE day_id = :day_id
                  AND transport_id = :transport_id
            ";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                ':day_id' => $dayId,
                ':transport_id' => $transportId
            ]);

            if ($stmt->rowCount() !== 1) {
                throw new OutOfBoundsException(
                    'Transportasi tidak ditemukan pada hari perjalanan.'
                );
            }

            $totalCost = $this->recalculateTotalCost(
                $itineraryId
            );

            $this->pdo->commit();

            return [
                'action' => 'removed',
                'itinerary_id' => $itineraryId,
                'day_id' => $dayId,
                'transport_id' => $transportId,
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