param(
    [string]$XamppPath = "C:\xampp",
    [string]$Database = "tripinaja_submission",
    [string]$AppUser = "tripinaja_app",
    [int]$DbPort = 3306,
    [int]$BackendPort = 8001
)

$ErrorActionPreference = "Stop"

$root = Split-Path $PSScriptRoot -Parent
$php = Join-Path $XamppPath "php\php.exe"
$backend = Join-Path $root "backend"

try {
    if (!(Test-Path $php) -or !(Test-Path "$backend\health.php")) {
        throw "PHP executable or backend source not found"
    }

    $listener = Get-NetTCPConnection `
        -LocalPort $BackendPort `
        -State Listen `
        -ErrorAction SilentlyContinue

    if ($listener) {
        throw "Backend port $BackendPort is already in use"
    }

    $securePassword = Read-Host `
        "Enter application database password" `
        -AsSecureString

    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR(
        $securePassword
    )

    try {
        $env:TRIPINAJA_DB_PASSWORD = `
            [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    }

    $env:TRIPINAJA_DB_HOST = "127.0.0.1"
    $env:TRIPINAJA_DB_PORT = "$DbPort"
    $env:TRIPINAJA_DB_NAME = $Database
    $env:TRIPINAJA_DB_USER = $AppUser

    Write-Host "`n=== TRIPINAJA BACKEND STARTUP ===" -ForegroundColor Cyan
    Write-Host "Database: $Database"
    Write-Host "Backend URL: http://127.0.0.1:$BackendPort/"
    Write-Host "Health URL: http://127.0.0.1:$BackendPort/health.php"
    Write-Host "Keep this window open. Press Ctrl+C to stop."

    & $php -S "127.0.0.1:$BackendPort" -t $backend

    if ($LASTEXITCODE -ne 0) {
        throw "PHP server exited with an error"
    }

} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1

} finally {
    foreach ($name in @(
        "TRIPINAJA_DB_PASSWORD",
        "TRIPINAJA_DB_HOST",
        "TRIPINAJA_DB_PORT",
        "TRIPINAJA_DB_NAME",
        "TRIPINAJA_DB_USER"
    )) {
        Remove-Item "Env:$name" -ErrorAction SilentlyContinue
    }
}