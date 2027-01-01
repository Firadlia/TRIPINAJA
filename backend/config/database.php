<?php

declare(strict_types=1);

function getConnection(): PDO
{
    $host = getenv('TRIPINAJA_DB_HOST') ?: '127.0.0.1';
    $port = getenv('TRIPINAJA_DB_PORT') ?: '3306';
    $database = getenv('TRIPINAJA_DB_NAME') ?: 'tripinaja_submission';
    $username = getenv('TRIPINAJA_DB_USER') ?: 'tripinaja_app';
    $password = getenv('TRIPINAJA_DB_PASSWORD');

    if ($password === false || $password === '') {
        throw new RuntimeException(
            'TRIPINAJA database password is missing.'
        );
    }

    $dsn = "mysql:host={$host};port={$port};dbname={$database};charset=utf8mb4";

    $options = [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false
    ];

    return new PDO(
        $dsn,
        $username,
        $password,
        $options
    );
}