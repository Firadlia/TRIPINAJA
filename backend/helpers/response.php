<?php

declare(strict_types=1);

class Response
{
    public static function json(
        array $data,
        int $statusCode = 200
    ): void {
        http_response_code($statusCode);

        header(
            'Content-Type: application/json; charset=UTF-8'
        );

        echo json_encode(
            $data,
            JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE
            | JSON_INVALID_UTF8_SUBSTITUTE
        );
    }

    public static function success(
        string $message,
        mixed $data = null,
        int $statusCode = 200
    ): void {
        self::json([
            'status' => 'success',
            'message' => $message,
            'data' => $data
        ], $statusCode);
    }

    public static function error(
        string $message,
        int $statusCode = 400
    ): void {
        self::json([
            'status' => 'error',
            'message' => $message,
            'data' => null
        ], $statusCode);
    }
}