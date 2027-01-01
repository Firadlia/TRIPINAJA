<?php
declare(strict_types=1);

class SmartRecommendation
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    private function fetchAll(
        string $sql,
        array $params
    ): array {
        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    private function toCents($value): int
    {
        return (int) round((float) $value * 100);
    }

    private function money(int $cents): string
    {
        return number_format($cents / 100, 2, '.', '');
    }

    // ==========================================
    // PREFERENCE PROCESSING
    // ==========================================

    private function tokenize(string $text): array
    {
        $text = mb_strtolower($text, 'UTF-8');

        $words = preg_split(
            '/[^\p{L}\p{N}]+/u',
            $text,
            -1,
            PREG_SPLIT_NO_EMPTY
        );

        $stopWords = [
            'wisata', 'dan', 'atau', 'yang',
            'dengan', 'di', 'ke', 'untuk',
            'saya', 'ingin', 'liburan',
            'perjalanan', 'tempat'
        ];

        $result = [];

        foreach ($words ?: [] as $word) {

            if (
                mb_strlen($word) >= 3 &&
                !in_array($word, $stopWords, true)
            ) {
                $result[] = $word;
            }
        }

        return array_values(array_unique($result));
    }

    private function preferenceScore(
        array $keywords,
        string $text
    ): float {
        if (count($keywords) === 0) {
            return 0.0;
        }

        $text = mb_strtolower($text, 'UTF-8');

        $synonyms = [
            'alam' => [
                'gunung', 'pegunungan', 'pantai',
                'hutan', 'danau', 'air terjun',
                'kawah', 'laut', 'alami'
            ],
            'pantai' => [
                'laut', 'pesisir', 'pasir',
                'kepulauan', 'bahari'
            ],
            'pegunungan' => [
                'gunung', 'kawah',
                'dataran tinggi', 'bukit'
            ],
            'budaya' => [
                'adat', 'tradisi', 'seni',
                'candi', 'warisan'
            ],
            'sejarah' => [
                'bersejarah', 'museum',
                'kolonial', 'candi', 'peninggalan'
            ],
            'kuliner' => [
                'makanan', 'kuliner', 'hidangan'
            ],
            'keluarga' => [
                'rekreasi', 'edukasi',
                'taman', 'satwa'
            ]
        ];

        $matched = 0;

        foreach ($keywords as $keyword) {

            $terms = array_merge(
                [$keyword],
                $synonyms[$keyword] ?? []
            );

            foreach ($terms as $term) {

                if (
                    mb_strpos(
                        $text,
                        $term,
                        0,
                        'UTF-8'
                    ) !== false
                ) {
                    $matched++;
                    break;
                }
            }
        }

        return $matched / count($keywords);
    }

    // ==========================================
    // RECOMMENDATION GENERATOR
    // ==========================================

    public function generate(
        int $travelerId,
        int $provinceId,
        int $duration,
        int $budgetRupiah,
        ?string $preference
    ): array {

        $budget = $budgetRupiah * 100;
        $nights = $duration - 1;

        $provinces = $this->fetchAll(
            'SELECT province_id, name
             FROM provinces
             WHERE province_id = :id',
            [':id' => $provinceId]
        );

        if (!$provinces) {
            throw new DomainException(
                'Provinsi tidak ditemukan.'
            );
        }

        if ($preference === null) {

            $profiles = $this->fetchAll(
                'SELECT preference
                 FROM travelers
                 WHERE user_id = :id',
                [':id' => $travelerId]
            );

            $preference =
                $profiles[0]['preference'] ?? '';
        }

        $keywords = $this->tokenize($preference);

        // Kandidat destinasi.

        $destinations = $this->fetchAll(
            'SELECT destinasi_id, name, lokasi,
                    deskripsi, harga, rating
             FROM destinations
             WHERE province_id = :province
             AND harga >= 0
             ORDER BY destinasi_id',
            [':province' => $provinceId]
        );

        if (count($destinations) < $duration) {

            throw new DomainException(
                'Destinasi yang tersedia hanya '
                . count($destinations)
                . '. Kurangi durasi perjalanan.'
            );
        }

        // Kandidat akomodasi.

        $accommodation = null;
        $accommodationCost = 0;

        if ($nights > 0) {

            $accommodations = $this->fetchAll(
                'SELECT accommodation_id, name,
                        lokasi, harga_per_malam, rating
                 FROM accommodations
                 WHERE province_id = :province
                 AND status_ketersediaan = 1
                 AND harga_per_malam >= 0
                 ORDER BY harga_per_malam ASC,
                          rating DESC,
                          accommodation_id ASC',
                [':province' => $provinceId]
            );

            if (!$accommodations) {
                throw new DomainException(
                    'Tidak ada akomodasi tersedia.'
                );
            }

            $accommodation = $accommodations[0];

            $accommodationCost = $this->toCents(
                $accommodation['harga_per_malam']
            ) * $nights;
        }

        // Kandidat transportasi.

        $transports = $this->fetchAll(
            'SELECT transport_id, jenis,
                    provider, harga
             FROM transports
             WHERE province_id = :province
             AND harga >= 0
             ORDER BY harga ASC, transport_id ASC',
            [':province' => $provinceId]
        );

        if (!$transports) {
            throw new DomainException(
                'Tidak ada transportasi tersedia.'
            );
        }

        $transport = $transports[0];

        $transportCost = $this->toCents(
            $transport['harga']
        );

        $destinationBudget = $budget
            - $accommodationCost
            - $transportCost;

        // Memeriksa biaya minimum destinasi.

        $prices = [];

        foreach ($destinations as $item) {
            $prices[] = $this->toCents($item['harga']);
        }

        sort($prices, SORT_NUMERIC);

        $minimumDestinationCost = array_sum(
            array_slice($prices, 0, $duration)
        );

        $minimumTotal = $minimumDestinationCost
            + $accommodationCost
            + $transportCost;

        if ($minimumTotal > $budget) {

            throw new DomainException(
                'Budget belum mencukupi. Estimasi '
                . 'biaya minimum Rp'
                . number_format(
                    $minimumTotal / 100,
                    0,
                    ',',
                    '.'
                )
                . '.'
            );
        }

        // ======================================
        // WEIGHTED SCORING
        // ======================================

        $allocation = $destinationBudget / $duration;

        foreach ($destinations as &$item) {

            $price = $this->toCents($item['harga']);

            $text = $item['name'] . ' '
                . ($item['deskripsi'] ?? '');

            $p = $this->preferenceScore(
                $keywords,
                $text
            );

            $r = max(
                0.0,
                min(1.0, (float) $item['rating'] / 5)
            );

            $h = $allocation > 0
                ? max(0.0, 1 - $price / $allocation)
                : ($price === 0 ? 1.0 : 0.0);

            $score = count($keywords) > 0
                ? 0.5 * $p + 0.3 * $r + 0.2 * $h
                : 0.6 * $r + 0.4 * $h;

            $item['score'] = round($score * 100, 2);

            $item['preference_score'] = round(
                $p * 100,
                2
            );

            $item['rating_score'] = round(
                $r * 100,
                2
            );

            $item['affordability_score'] = round(
                $h * 100,
                2
            );

            $item['_price_cents'] = $price;

            $item['reason'] = count($keywords) === 0
                ? 'Dipilih berdasarkan rating dan harga.'
                : 'Kecocokan preferensi '
                    . $item['preference_score']
                    . '%, rating '
                    . $item['rating']
                    . '/5.';
        }

        unset($item);

        usort(
            $destinations,
            static function (array $a, array $b): int {

                return ($b['score'] <=> $a['score'])
                    ?: ($a['_price_cents']
                        <=> $b['_price_cents'])
                    ?: ($a['destinasi_id']
                        <=> $b['destinasi_id']);
            }
        );

        // ======================================
        // BUDGET-CONSTRAINED SELECTION
        // ======================================

        $selected = [];
        $remaining = $destinationBudget;

        foreach ($destinations as $index => $item) {

            if (count($selected) >= $duration) {
                break;
            }

            $slotsLeft = $duration
                - count($selected)
                - 1;

            $futurePrices = [];

            foreach (
                array_slice($destinations, $index + 1)
                as $future
            ) {
                $futurePrices[] = $future['_price_cents'];
            }

            if (count($futurePrices) < $slotsLeft) {
                continue;
            }

            sort($futurePrices, SORT_NUMERIC);

            $reserve = array_sum(
                array_slice(
                    $futurePrices,
                    0,
                    $slotsLeft
                )
            );

            $price = $item['_price_cents'];

            if ($price + $reserve > $remaining) {
                continue;
            }

            $remaining -= $price;

            unset($item['_price_cents']);

            $selected[] = $item;
        }

        if (count($selected) !== $duration) {

            throw new DomainException(
                'Kombinasi perjalanan belum ditemukan.'
            );
        }

        // ======================================
        // DAILY ITINERARY PREVIEW
        // ======================================

        $days = [];

        foreach ($selected as $index => $destination) {

            $days[] = [
                'hari_ke' => $index + 1,
                'destination' => $destination,
                'accommodation' => $index === 0
                    ? $accommodation
                    : null,
                'jumlah_malam' => $index === 0
                    ? $nights
                    : 0,
                'transport' => $index === 0
                    ? $transport
                    : null
            ];
        }

        $destinationCost = $destinationBudget
            - $remaining;

        $total = $destinationCost
            + $accommodationCost
            + $transportCost;

        $averageScore = array_sum(
            array_column($selected, 'score')
        ) / count($selected);

        return [
            'province_id' => $provinceId,
            'province_name' => $provinces[0]['name'],
            'duration' => $duration,
            'nights' => $nights,
            'preference' => $preference,
            'keywords' => $keywords,
            'budget' => $this->money($budget),
            'destination_cost' =>
                $this->money($destinationCost),
            'accommodation_cost' =>
                $this->money($accommodationCost),
            'transport_cost' =>
                $this->money($transportCost),
            'total_cost' => $this->money($total),
            'remaining_budget' =>
                $this->money($budget - $total),
            'budget_usage' => round(
                $total / $budget * 100,
                2
            ),
            'average_score' => round(
                $averageScore,
                2
            ),
            'within_budget' => $total <= $budget,
            'accommodation' => $accommodation,
            'transport' => $transport,
            'days' => $days,
            'method' => 'Content-Based Weighted Scoring',
            'disclaimer' =>
                'Estimasi berdasarkan katalog. '
                . 'Bukan optimasi rute atau reservasi aktual.'
        ];
    }
}