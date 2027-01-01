<?php
declare(strict_types=1);

class ItineraryManagement
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    private function validateId(int $id): void
    {
        if ($id < 1 || $id > 2147483647) {
            throw new InvalidArgumentException(
                'ID tidak valid.'
            );
        }
    }

    private function requireOwnedItinerary(
        int $travelerId,
        int $itineraryId
    ): array {
        $stmt = $this->pdo->prepare(
            'SELECT itinerary_id,
                    traveler_id,
                    title,
                    total_hari,
                    total_biaya,
                    budget
             FROM itineraries
             WHERE itinerary_id = :itinerary_id
               AND traveler_id = :traveler_id
             FOR UPDATE'
        );

        $stmt->execute([
            'itinerary_id' => $itineraryId,
            'traveler_id' => $travelerId
        ]);

        $itinerary = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($itinerary === false) {
            throw new OutOfBoundsException(
                'Itinerary tidak ditemukan.'
            );
        }

        return $itinerary;
    }

    private function getLockedDays(
        int $itineraryId,
        int $expectedDays
    ): array {
        $stmt = $this->pdo->prepare(
            'SELECT day_id,
                    hari_ke,
                    catatan,
                    jumlah_malam,
                    accommodation_id
             FROM itinerary_days
             WHERE itinerary_id = :itinerary_id
             ORDER BY hari_ke ASC
             FOR UPDATE'
        );

        $stmt->execute([
            'itinerary_id' => $itineraryId
        ]);

        $days = $stmt->fetchAll(PDO::FETCH_ASSOC);

        if (count($days) !== $expectedDays) {
            throw new RuntimeException(
                'Jumlah hari itinerary tidak konsisten.'
            );
        }

        foreach ($days as $index => $day) {
            if ((int) $day['hari_ke'] !== $index + 1) {
                throw new RuntimeException(
                    'Urutan hari itinerary tidak konsisten.'
                );
            }
        }

        return $days;
    }

    private function validateDurationReduction(
        array $days,
        int $newDuration
    ): void {
        $destinationStmt = $this->pdo->prepare(
            'SELECT COUNT(*)
             FROM itinerary_day_destinations
             WHERE day_id = :day_id'
        );

        $transportStmt = $this->pdo->prepare(
            'SELECT COUNT(*)
             FROM itinerary_day_transports
             WHERE day_id = :day_id'
        );

        foreach ($days as $day) {

            $dayId = (int) $day['day_id'];
            $dayNumber = (int) $day['hari_ke'];
            $nights = (int) $day['jumlah_malam'];

            if ($dayNumber <= $newDuration) {

                if (
                    $nights > 0 &&
                    $dayNumber + $nights > $newDuration
                ) {
                    throw new DomainException(
                        'Durasi tidak dapat dikurangi karena '
                        . 'alokasi akomodasi hari ke-'
                        . $dayNumber
                        . ' melebihi durasi baru.'
                    );
                }

                continue;
            }

            $destinationStmt->execute([
                'day_id' => $dayId
            ]);

            $destinationCount =
                (int) $destinationStmt->fetchColumn();

            $transportStmt->execute([
                'day_id' => $dayId
            ]);

            $transportCount =
                (int) $transportStmt->fetchColumn();

            $hasNotes =
                $day['catatan'] !== null &&
                trim((string) $day['catatan']) !== '';

            $hasAccommodation =
                $day['accommodation_id'] !== null ||
                $nights > 0;

            if (
                $destinationCount > 0 ||
                $transportCount > 0 ||
                $hasNotes ||
                $hasAccommodation
            ) {
                throw new DomainException(
                    'Hari ke-' . $dayNumber
                    . ' masih memiliki data perjalanan. '
                    . 'Hapus komponennya terlebih dahulu.'
                );
            }
        }
    }

    public function update(
        int $travelerId,
        int $itineraryId,
        string $title,
        int $totalHari
    ): array {
        $this->validateId($travelerId);
        $this->validateId($itineraryId);

        $title = trim($title);

        if (
            $title === '' ||
            !mb_check_encoding($title, 'UTF-8') ||
            mb_strlen($title, 'UTF-8') > 150
        ) {
            throw new InvalidArgumentException(
                'Judul harus terdiri dari 1 sampai 150 karakter.'
            );
        }

        if ($totalHari < 1 || $totalHari > 30) {
            throw new InvalidArgumentException(
                'Durasi harus antara 1 sampai 30 hari.'
            );
        }

        $this->pdo->beginTransaction();

        try {
            $current = $this->requireOwnedItinerary(
                $travelerId,
                $itineraryId
            );

            $oldDuration = (int) $current['total_hari'];

            $days = $this->getLockedDays(
                $itineraryId,
                $oldDuration
            );

            $addedDays = 0;
            $removedDays = 0;

            $changed =
                $title !== (string) $current['title'] ||
                $totalHari !== $oldDuration;

            if ($totalHari < $oldDuration) {

                $this->validateDurationReduction(
                    $days,
                    $totalHari
                );

                $delete = $this->pdo->prepare(
                    'DELETE FROM itinerary_days
                     WHERE itinerary_id = :itinerary_id
                       AND hari_ke > :total_hari'
                );

                $delete->execute([
                    'itinerary_id' => $itineraryId,
                    'total_hari' => $totalHari
                ]);

                $removedDays = $delete->rowCount();

                if (
                    $removedDays !==
                    $oldDuration - $totalHari
                ) {
                    throw new RuntimeException(
                        'Pengurangan hari tidak konsisten.'
                    );
                }
            }

            if ($changed) {

                $update = $this->pdo->prepare(
                    'UPDATE itineraries
                     SET title = :title,
                         total_hari = :total_hari
                     WHERE itinerary_id = :itinerary_id
                       AND traveler_id = :traveler_id'
                );

                $update->execute([
                    'title' => $title,
                    'total_hari' => $totalHari,
                    'itinerary_id' => $itineraryId,
                    'traveler_id' => $travelerId
                ]);
            }

            if ($totalHari > $oldDuration) {

                $insert = $this->pdo->prepare(
                    'INSERT INTO itinerary_days (
                        itinerary_id,
                        hari_ke,
                        catatan,
                        jumlah_malam,
                        accommodation_id
                     ) VALUES (
                        :itinerary_id,
                        :hari_ke,
                        NULL,
                        0,
                        NULL
                     )'
                );

                for (
                    $day = $oldDuration + 1;
                    $day <= $totalHari;
                    $day++
                ) {
                    $insert->execute([
                        'itinerary_id' => $itineraryId,
                        'hari_ke' => $day
                    ]);

                    $addedDays++;
                }
            }

            $result = $this->requireOwnedItinerary(
                $travelerId,
                $itineraryId
            );

            $finalDays = $this->getLockedDays(
                $itineraryId,
                $totalHari
            );

            if (
                (string) $result['total_biaya'] !==
                (string) $current['total_biaya'] ||
                (string) $result['budget'] !==
                (string) $current['budget']
            ) {
                throw new RuntimeException(
                    'Biaya atau budget berubah secara tidak terduga.'
                );
            }

            $this->pdo->commit();

            return [
                'action' => $changed
                    ? 'updated'
                    : 'unchanged',
                'itinerary_id' => $itineraryId,
                'traveler_id' => $travelerId,
                'title' => (string) $result['title'],
                'old_total_hari' => $oldDuration,
                'total_hari' => $totalHari,
                'actual_days' => count($finalDays),
                'added_days' => $addedDays,
                'removed_days' => $removedDays,
                'total_biaya' =>
                    (string) $result['total_biaya'],
                'budget' =>
                    (string) $result['budget']
            ];

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    public function delete(
        int $travelerId,
        int $itineraryId
    ): array {
        $this->validateId($travelerId);
        $this->validateId($itineraryId);

        $this->pdo->beginTransaction();

        try {
            $current = $this->requireOwnedItinerary(
                $travelerId,
                $itineraryId
            );

            $days = $this->getLockedDays(
                $itineraryId,
                (int) $current['total_hari']
            );

            $stmt = $this->pdo->prepare(
                'DELETE FROM itineraries
                 WHERE itinerary_id = :itinerary_id
                   AND traveler_id = :traveler_id'
            );

            $stmt->execute([
                'itinerary_id' => $itineraryId,
                'traveler_id' => $travelerId
            ]);

            if ($stmt->rowCount() !== 1) {
                throw new RuntimeException(
                    'Penghapusan itinerary gagal.'
                );
            }

            $check = $this->pdo->prepare(
                'SELECT COUNT(*)
                 FROM itinerary_days
                 WHERE itinerary_id = :itinerary_id'
            );

            $check->execute([
                'itinerary_id' => $itineraryId
            ]);

            if ((int) $check->fetchColumn() !== 0) {
                throw new RuntimeException(
                    'Data hari itinerary belum terhapus.'
                );
            }

            $this->pdo->commit();

            return [
                'action' => 'deleted',
                'itinerary_id' => $itineraryId,
                'traveler_id' => $travelerId,
                'title' => (string) $current['title'],
                'deleted_days' => count($days)
            ];

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }
}