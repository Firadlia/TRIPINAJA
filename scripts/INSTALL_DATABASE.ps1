param(
    [string]$XamppPath = "C:\xampp",
    [string]$Database = "tripinaja_submission",
    [string]$AppUser = "tripinaja_app",
    [int]$DbPort = 3306,
    [switch]$UseExistingDatabase,
    [switch]$RootPassword
)

$ErrorActionPreference = "Stop"

$root = Split-Path $PSScriptRoot -Parent
$mysql = Join-Path $XamppPath "mysql\bin\mysql.exe"
$sql = Join-Path $root "database\tripinaja.sql"

try {
    Write-Host "`n=== TRIPINAJA DATABASE INSTALLATION ===" -ForegroundColor Cyan

    if (!(Test-Path $mysql) -or !(Test-Path $sql)) {
        throw "MySQL executable or SQL file not found"
    }

    if ($Database -notmatch '^[A-Za-z0-9_]{1,64}$') {
        throw "Invalid database name"
    }

    if ($AppUser -notmatch '^[A-Za-z0-9_]{1,32}$') {
        throw "Invalid database username"
    }

    if ($Database -in @(
        "mysql",
        "information_schema",
        "performance_schema",
        "sys",
        "tripinaja_dev"
    )) {
        throw "Protected database name"
    }

    $connection = @(
        "--host=127.0.0.1",
        "--port=$DbPort",
        "--user=root"
    )

    if ($RootPassword) {
        $connection += "--password"
    }

    $existing = & $mysql @connection `
        --batch `
        --skip-column-names `
        "--execute=SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='$Database';"

    if ($LASTEXITCODE -ne 0) {
        throw "Database server connection failed"
    }

    if ("$existing".Trim() -eq "1") {

        if (!$UseExistingDatabase) {
            throw "Database already exists. No data overwritten."
        }

        Write-Host "Using existing database: $Database" -ForegroundColor Yellow

    } else {

        if ($UseExistingDatabase) {
            throw "Requested existing database was not found"
        }

        & $mysql @connection `
            "--execute=CREATE DATABASE $Database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

        if ($LASTEXITCODE -ne 0) {
            throw "Database creation failed"
        }

        $sqlPath = $sql.Replace('\','/')

        & $mysql @connection `
            "--database=$Database" `
            "--execute=source $sqlPath"

        if ($LASTEXITCODE -ne 0) {
            throw "SQL import failed"
        }

        Write-Host "Database import: PASS" -ForegroundColor Green
    }

    $check = @"
SELECT
    (SELECT COUNT(*) FROM information_schema.TABLES
     WHERE TABLE_SCHEMA=DATABASE()) = 12
    AND (SELECT COUNT(*) FROM provinces) = 38
    AND (SELECT COUNT(*) FROM destinations) = 190
    AND (SELECT COUNT(*) FROM accommodations) = 190
    AND (SELECT COUNT(*) FROM transports) = 190;
"@

    $valid = & $mysql @connection `
        "--database=$Database" `
        --batch `
        --skip-column-names `
        "--execute=$check"

    if ($LASTEXITCODE -ne 0 -or "$valid".Trim() -ne "1") {
        throw "Database acceptance checks failed"
    }

    $existingUser = & $mysql @connection `
        --batch `
        --skip-column-names `
        "--execute=SELECT COUNT(*) FROM mysql.user WHERE User='$AppUser' AND Host='127.0.0.1';"

    if ($LASTEXITCODE -ne 0) {
        throw "Database user inspection failed"
    }

    if ("$existingUser".Trim() -ne "0") {
        throw "Application database user already exists. No credentials changed."
    }

    $securePassword = Read-Host `
        "Create application database password (minimum 16 characters, letters and numbers)" `
        -AsSecureString

    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR(
        $securePassword
    )

    try {
        $password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)

        if ($password -notmatch '^[A-Za-z0-9]{16,72}$') {
            throw "Password must contain 16-72 letters or numbers"
        }

        $grant = @"
CREATE USER '$AppUser'@'127.0.0.1' IDENTIFIED BY '$password';
GRANT SELECT, INSERT, UPDATE, DELETE ON $Database.* TO '$AppUser'@'127.0.0.1';
"@

        $grant | & $mysql @connection

        if ($LASTEXITCODE -ne 0) {
            throw "Application database user creation failed"
        }

    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
        Remove-Variable password, grant -ErrorAction SilentlyContinue
    }

    Write-Host "`n=== INSTALLATION SUMMARY ===" -ForegroundColor Cyan
    Write-Host "Database: $Database"
    Write-Host "Application user: $AppUser"
    Write-Host "Database verification: PASS"
    Write-Host "Application permissions: SELECT, INSERT, UPDATE, DELETE"
    Write-Host "Password saved in project: NO"
    Write-Host "`nTRIPINAJA DATABASE INSTALLATION: PASS" -ForegroundColor Green

} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "TRIPINAJA DATABASE INSTALLATION: FAIL" -ForegroundColor Red
    exit 1
}