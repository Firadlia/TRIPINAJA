<?php

declare(strict_types=1);

class ItineraryBudget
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

    private function validateBudget(
        mixed $budget
    ): string {
        if (!is_string($budget) && !is_int($budget)) {
            throw new InvalidArgumentException(
                'Budget harus berupa angka desimal yang valid.'
            );
        }

        $value = trim((string) $budget);

        if (
            !preg_match(
                '/\A(?:0|[1-9][0-9]{0,12})(?:\.[0-9]{1,2})?\z/',
                $value
            )
        ) {
            throw new InvalidArgumentException(
                'Budget harus bernilai 0 sampai '
                . '9999999999999.99 dengan maksimal '
                . 'dua angka desimal.'
            );
        }

        $parts = explode('.', $value, 2);

        return $parts[0] . '.'
            . str_pad($parts[1] ?? '', 2, '0');
    }

    private function requireOwnedItinerary(
        int $itineraryId,
        int $travelerId,
        bool $lock = false
    ): array {
        $this->validateId(
            $itineraryId,
            'itinerary_id'
        );

        $this->validateId(
            $travelerId,
            'traveler_id'
        );

        $sql = '
            SELECT
                itinerary_id,
                traveler_id,
                title,
                total_hari,
                total_biaya,
                budget
            FROM itineraries
            WHERE itinerary_id = :itinerary_id
              AND traveler_id = :traveler_id
        ';

        if ($lock) {
            $sql .= ' FOR UPDATE';
        }

        $stmt = $this->pdo->prepare($sql);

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

    private function toCents(string $value): int
    {
        $parts = explode('.', $value, 2);

        return ((int) $parts[0] * 100)
            + (int) str_pad(
                $parts[1] ?? '',
                2,
                '0'
            );
    }

    private function formatCents(int $value): string
    {
        $negative = $value < 0;
        $absolute = abs($value);

        return ($negative ? '-' : '')
            . intdiv($absolute, 100)
            . '.'
            . str_pad(
                (string) ($absolute % 100),
                2,
                '0',
                STR_PAD_LEFT
            );
    }

    private function buildSummary(
        array $itinerary
    ): array {
        $budget = $this->toCents(
            (string) $itinerary['budget']
        );

        $totalCost = $this->toCents(
            (string) $itinerary['total_biaya']
        );

        $remaining = null;
        $usagePercentage = null;
        $overBudget = 0;

        if ($budget === 0) {
            $status = 'not_set';
        } else {
            $remaining = $budget - $totalCost;

            $usagePercentage = round(
                ($totalCost / $budget) * 100,
                2
            );

            if ($totalCost > $budget) {
                $status = 'over_budget';
                $overBudget = $totalCost - $budget;
            } elseif ($totalCost === $budget) {
                $status = 'exact_budget';
            } else {
                $status = 'within_budget';
            }
        }

        return [
            'itinerary_id' =>
                (int) $itinerary['itinerary_id'],

            'traveler_id' =>
                (int) $itinerary['traveler_id'],

            'title' =>
                (string) $itinerary['title'],

            'total_hari' =>
                (int) $itinerary['total_hari'],

            'budget' =>
                $this->formatCents($budget),

            'total_biaya' =>
                $this->formatCents($totalCost),

            'remaining_budget' =>
                $remaining === null
                    ? null
                    : $this->formatCents($remaining),

            'over_budget_amount' =>
                $this->formatCents($overBudget),

            'usage_percentage' =>
                $usagePercentage,

            'budget_status' =>
                $status,

            'has_budget' =>
                $budget > 0
        ];
    }

    public function getBudgetSummary(
        int $travelerId,
        int $itineraryId
    ): array {
        $itinerary = $this->requireOwnedItinerary(
            $itineraryId,
            $travelerId
        );

        return $this->buildSummary($itinerary);
    }

    public function setBudget(
        int $travelerId,
        int $itineraryId,
        mixed $budget
    ): array {
        $normalizedBudget = $this->validateBudget(
            $budget
        );

        $this->pdo->beginTransaction();

        try {
            $itinerary = $this->requireOwnedItinerary(
                $itineraryId,
                $travelerId,
                true
            );

            $oldBudget = $this->toCents(
                (string) $itinerary['budget']
            );

            $newBudget = $this->toCents(
                $normalizedBudget
            );

            if ($oldBudget === $newBudget) {
                $action = 'unchanged';
            } else {
                $stmt = $this->pdo->prepare('
                    UPDATE itineraries
                    SET budget = :budget
                    WHERE itinerary_id = :itinerary_id
                      AND traveler_id = :traveler_id
                ');

                $stmt->execute([
                    'budget' => $normalizedBudget,
                    'itinerary_id' => $itineraryId,
                    'traveler_id' => $travelerId
                ]);

                if ($newBudget === 0) {
                    $action = 'removed';
                } elseif ($oldBudget === 0) {
                    $action = 'added';
                } else {
                    $action = 'updated';
                }
            }

            $updated = $this->requireOwnedItinerary(
                $itineraryId,
                $travelerId
            );

            $result = array_merge(
                ['action' => $action],
                $this->buildSummary($updated)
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

    public function removeBudget(
        int $travelerId,
        int $itineraryId
    ): array {
        return $this->setBudget(
            $travelerId,
            $itineraryId,
            '0.00'
        );
    }
}