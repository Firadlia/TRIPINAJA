<?php
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/Auth.php';
require_once __DIR__ . '/../models/SmartRecommendation.php';

header('Cache-Control: no-store');

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    header('Allow: POST');
    Response::error('Method tidak diizinkan.', 405);
    exit;
}

$pdo = null;

try {

    $pdo = getConnection();

    $user = Auth::requireTraveler($pdo);

    $travelerId = (int) $user['id'];

    $contentType = strtolower(trim(explode(
        ';',
        $_SERVER['CONTENT_TYPE'] ?? ''
    )[0]));

    if ($contentType !== 'application/json') {
        Response::error(
            'Content-Type harus application/json.',
            415
        );
        exit;
    }

    $input = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (
        json_last_error() !== JSON_ERROR_NONE ||
        !is_array($input)
    ) {
        Response::error(
            'Format request tidak valid.',
            400
        );
        exit;
    }

    $provinceId = filter_var(
        $input['province_id'] ?? null,
        FILTER_VALIDATE_INT,
        ['options' => [
            'min_range' => 1,
            'max_range' => 2147483647
        ]]
    );

    $duration = filter_var(
        $input['duration'] ?? null,
        FILTER_VALIDATE_INT,
        ['options' => [
            'min_range' => 1,
            'max_range' => 30
        ]]
    );

    $budget = filter_var(
        $input['budget'] ?? null,
        FILTER_VALIDATE_INT,
        ['options' => [
            'min_range' => 1,
            'max_range' => 1000000000
        ]]
    );

    $title = $input['title'] ?? '';

    $preference = $input['preference'] ?? null;

    $expectedPlan = $input['expected_plan'] ?? null;

    if (
        $provinceId === false ||
        $duration === false ||
        $budget === false ||
        !is_string($title) ||
        trim($title) === '' ||
        mb_strlen(trim($title)) > 150 ||
        !is_array($expectedPlan)
    ) {
        Response::error(
            'Parameter penyimpanan tidak valid.',
            422
        );
        exit;
    }

    if (
        $preference !== null &&
        (
            !is_string($preference) ||
            mb_strlen($preference) > 255
        )
    ) {
        Response::error(
            'Preferensi tidak valid.',
            422
        );
        exit;
    }

    $title = trim($title);

    // ======================================
    // BEGIN TRANSACTION
    // ======================================

    $pdo->beginTransaction();

    // Lock catalog rows to prevent changes
    // during recommendation persistence.

    $lockQueries = [
        'SELECT destinasi_id
         FROM destinations
         WHERE province_id = :province
         FOR UPDATE',

        'SELECT accommodation_id
         FROM accommodations
         WHERE province_id = :province
         FOR UPDATE',

        'SELECT transport_id
         FROM transports
         WHERE province_id = :province
         FOR UPDATE'
    ];

    foreach ($lockQueries as $sql) {

        $lock = $pdo->prepare($sql);

        $lock->execute([
            ':province' => $provinceId
        ]);

        $lock->fetchAll(PDO::FETCH_ASSOC);
        $lock->closeCursor();
    }

    // Recalculate recommendation server-side.
    // Never trust client-supplied cost values.

    $model = new SmartRecommendation($pdo);

    $plan = $model->generate(
        $travelerId,
        $provinceId,
        $duration,
        $budget,
        $preference
    );

    if (!$plan['within_budget']) {

        throw new DomainException(
            'Rekomendasi melebihi anggaran.'
        );
    }

    // Confirm the recalculated plan matches
    // the recommendation approved by traveler.

    $actualPlan = [
        'destination_ids' => array_map(
            static fn(array $day): int =>
                (int) $day['destination']['destinasi_id'],
            $plan['days']
        ),
        'accommodation_id' => isset(
            $plan['accommodation']['accommodation_id']
        )
            ? (int) $plan['accommodation']['accommodation_id']
            : null,
        'transport_id' =>
            (int) $plan['transport']['transport_id'],
        'total_cost' => $plan['total_cost']
    ];

    if (
        ($expectedPlan['destination_ids'] ?? null)
            !== $actualPlan['destination_ids'] ||
        ($expectedPlan['accommodation_id'] ?? null)
            !== $actualPlan['accommodation_id'] ||
        ($expectedPlan['transport_id'] ?? null)
            !== $actualPlan['transport_id'] ||
        ($expectedPlan['total_cost'] ?? null)
            !== $actualPlan['total_cost']
    ) {

        $pdo->rollBack();

        Response::error(
            'Rekomendasi berubah. Buat preview baru sebelum menyimpan.',
            409
        );

        exit;
    }

    // ======================================
    // CREATE ITINERARY
    // ======================================

    $stmt = $pdo->prepare(
        'INSERT INTO itineraries
         (
             traveler_id,
             title,
             total_hari,
             total_biaya,
             budget
         )
         VALUES
         (
             :traveler,
             :title,
             :duration,
             :total,
             :budget
         )'
    );

    $stmt->execute([
        ':traveler' => $travelerId,
        ':title' => $title,
        ':duration' => $duration,
        ':total' => $plan['total_cost'],
        ':budget' => $plan['budget']
    ]);

    $itineraryId = (int) $pdo->lastInsertId();

    if ($itineraryId <= 0) {

        throw new RuntimeException(
            'Invalid itinerary ID.'
        );
    }

    // ======================================
    // CREATE ITINERARY DAYS
    // ======================================

    $dayStmt = $pdo->prepare(
        'INSERT INTO itinerary_days
         (
             itinerary_id,
             hari_ke,
             jumlah_malam,
             accommodation_id
         )
         VALUES
         (
             :itinerary,
             :day,
             :nights,
             :accommodation
         )'
    );

    $destinationStmt = $pdo->prepare(
        'INSERT INTO itinerary_day_destinations
         (day_id, destinasi_id)
         VALUES (:day, :destination)'
    );

    $transportStmt = $pdo->prepare(
        'INSERT INTO itinerary_day_transports
         (day_id, transport_id)
         VALUES (:day, :transport)'
    );

    foreach ($plan['days'] as $day) {

        $accommodationId =
            isset($day['accommodation']['accommodation_id'])
            ? (int) $day['accommodation']['accommodation_id']
            : null;

        $dayStmt->execute([
            ':itinerary' => $itineraryId,
            ':day' => (int) $day['hari_ke'],
            ':nights' => (int) $day['jumlah_malam'],
            ':accommodation' => $accommodationId
        ]);

        $dayId = (int) $pdo->lastInsertId();

        if ($dayId <= 0) {

            throw new RuntimeException(
                'Invalid itinerary day ID.'
            );
        }

        $destinationStmt->execute([
            ':day' => $dayId,
            ':destination' =>
                (int) $day['destination']['destinasi_id']
        ]);

        if (isset($day['transport']['transport_id'])) {

            $transportStmt->execute([
                ':day' => $dayId,
                ':transport' =>
                    (int) $day['transport']['transport_id']
            ]);
        }
    }

    // ======================================
    // COMMIT
    // ======================================

    $pdo->commit();

    Response::success(
        'Rekomendasi berhasil disimpan.',
        [
            'itinerary_id' => $itineraryId,
            'title' => $title,
            'total_hari' => $duration,
            'total_biaya' => $plan['total_cost'],
            'budget' => $plan['budget'],
            'remaining_budget' =>
                $plan['remaining_budget']
        ]
    );

    exit;

} catch (DomainException $e) {

    if ($pdo !== null && $pdo->inTransaction()) {
        $pdo->rollBack();
    }

    Response::error(
        $e->getMessage(),
        422
    );

} catch (Throwable $e) {

    if ($pdo !== null && $pdo->inTransaction()) {
        $pdo->rollBack();
    }

    error_log(
        'Recommendation save failed: '
        . $e->getMessage()
    );

    Response::error(
        'Rekomendasi gagal disimpan.',
        500
    );
}