<?php
declare(strict_types=1);

class ItineraryNote
{
    private PDO $pdo;

    public const MAX_NOTE_LENGTH = 2000;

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
        int $travelerId,
        int $dayId
    ): array {
        $sql = "
            SELECT
                i.itinerary_id,
                i.traveler_id,
                i.total_biaya,
                id.day_id,
                id.hari_ke,
                id.catatan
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
                'Hari perjalanan tidak ditemukan.'
            );
        }

        return $day;
    }

    private function validateNote(
        string $catatan
    ): string {
        if (!mb_check_encoding($catatan, 'UTF-8')) {
            throw new InvalidArgumentException(
                'Encoding catatan tidak valid.'
            );
        }

        if (str_contains($catatan, "\0")) {
            throw new InvalidArgumentException(
                'Catatan mengandung karakter tidak valid.'
            );
        }

        $catatan = str_replace(
            ["\r\n", "\r"],
            "\n",
            $catatan
        );

        $catatan = trim($catatan);

        if (
            $catatan === '' ||
            preg_match('/^\s*$/u', $catatan) === 1
        ) {
            throw new InvalidArgumentException(
                'Catatan perjalanan tidak boleh kosong.'
            );
        }

        if (
            mb_strlen($catatan, 'UTF-8')
            > self::MAX_NOTE_LENGTH
        ) {
            throw new InvalidArgumentException(
                'Catatan maksimal 2000 karakter.'
            );
        }

        return $catatan;
    }

    private function buildResult(
        array $day,
        ?string $catatan,
        string $action
    ): array {
        return [
            'action' => $action,
            'itinerary_id' => (int) $day['itinerary_id'],
            'day_id' => (int) $day['day_id'],
            'hari_ke' => (int) $day['hari_ke'],
            'catatan' => $catatan,
            'note_length' => $catatan === null
                ? 0
                : mb_strlen($catatan, 'UTF-8'),
            'total_biaya' => (string) $day['total_biaya']
        ];
    }

    public function saveNote(
        int $travelerId,
        int $dayId,
        string $catatan
    ): array {
        $this->validateId($travelerId, 'Traveler ID');
        $this->validateId($dayId, 'Day ID');

        $catatan = $this->validateNote($catatan);

        $this->pdo->beginTransaction();

        try {
            $day = $this->requireOwnedDay(
                $travelerId,
                $dayId
            );

            $previous = $day['catatan'];

            if ($previous === $catatan) {
                $action = 'unchanged';
            } else {
                $action = (
                    $previous === null ||
                    trim((string) $previous) === ''
                ) ? 'added' : 'updated';

                $stmt = $this->pdo->prepare("
                    UPDATE itinerary_days
                    SET catatan = :catatan
                    WHERE day_id = :day_id
                ");

                $stmt->execute([
                    'catatan' => $catatan,
                    'day_id' => $dayId
                ]);
            }

            $result = $this->buildResult(
                $day,
                $catatan,
                $action
            );

            $this->pdo->commit();

            return $result;

        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    public function removeNote(
        int $travelerId,
        int $dayId
    ): array {
        $this->validateId($travelerId, 'Traveler ID');
        $this->validateId($dayId, 'Day ID');

        $this->pdo->beginTransaction();

        try {
            $day = $this->requireOwnedDay(
                $travelerId,
                $dayId
            );

            if (
                $day['catatan'] === null ||
                trim((string) $day['catatan']) === ''
            ) {
                throw new OutOfBoundsException(
                    'Catatan perjalanan belum tersedia.'
                );
            }

            $stmt = $this->pdo->prepare("
                UPDATE itinerary_days
                SET catatan = NULL
                WHERE day_id = :day_id
            ");

            $stmt->execute([
                'day_id' => $dayId
            ]);

            $result = $this->buildResult(
                $day,
                null,
                'removed'
            );

            $this->pdo->commit();

            return $result;

        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }
}