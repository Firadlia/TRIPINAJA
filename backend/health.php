<?php

declare(strict_types=1);

header("Content-Type: application/json; charset=UTF-8");

require_once __DIR__ . '/config/database.php';

try {
    $pdo = getConnection();

    $databaseName = $pdo
        ->query("SELECT DATABASE()")
        ->fetchColumn();

    http_response_code(200);

    echo json_encode([
        "status" => "success",
        "application" => "TRIPINAJA",
        "message" => "Backend TRIPINAJA berhasil dijalankan",
        "php_version" => PHP_VERSION,
        "pdo_mysql" => extension_loaded("pdo_mysql"),
        "database" => [
            "status" => "connected",
            "name" => $databaseName,
            "message" => "Koneksi database berhasil"
        ]
    ], JSON_PRETTY_PRINT);

} catch (Throwable $e) {

    error_log($e->getMessage());

    http_response_code(503);

    echo json_encode([
        "status" => "error",
        "application" => "TRIPINAJA",
        "message" => "Koneksi database belum berhasil",
        "php_version" => PHP_VERSION,
        "pdo_mysql" => extension_loaded("pdo_mysql"),
        "database" => [
            "status" => "disconnected",
            "name" => null
        ]
    ], JSON_PRETTY_PRINT);
}