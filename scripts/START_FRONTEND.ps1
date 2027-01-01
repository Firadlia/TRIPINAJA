param(
    [string]$MavenPath = "",
    [string]$BackendUrl = "http://127.0.0.1:8001/",
    [int]$FrontendPort = 8080
)

$ErrorActionPreference = "Stop"

$root = Split-Path $PSScriptRoot -Parent
$frontend = Join-Path $root "frontend"

$originalLocation = Get-Location

try {
    if (!(Test-Path "$frontend\pom.xml")) {
        throw "Frontend project not found"
    }

    $listener = Get-NetTCPConnection `
        -LocalPort $FrontendPort `
        -State Listen `
        -ErrorAction SilentlyContinue

    if ($listener) {
        throw "Frontend port $FrontendPort is already in use"
    }

    if (!(Get-Command java -ErrorAction SilentlyContinue)) {
        throw "Java JDK is not available in PATH"
    }

    if ([string]::IsNullOrWhiteSpace($MavenPath)) {

        $mvn = Get-Command mvn.cmd -ErrorAction SilentlyContinue

        if ($mvn) {
            $MavenPath = $mvn.Source
        } else {
            $MavenPath = Join-Path $frontend "mvnw.cmd"
        }
    }

    if (!(Test-Path $MavenPath)) {
        throw "Maven executable not found"
    }

    $BackendUrl = $BackendUrl.TrimEnd('/') + '/'

    $health = Invoke-RestMethod `
        -Uri ($BackendUrl + "health.php") `
        -TimeoutSec 10

    if ($health.status -ne "success") {
        throw "Backend health check failed"
    }

    $env:TRIPINAJA_BACKEND_URL = $BackendUrl

    Write-Host "`n=== TRIPINAJA FRONTEND STARTUP ===" -ForegroundColor Cyan
    Write-Host "Backend health: PASS"
    Write-Host "Connected database: $($health.database.name)"
    Write-Host "Frontend URL: http://localhost:$FrontendPort/"
    Write-Host "Keep this window open. Press Ctrl+C to stop."

    Set-Location $frontend

    & $MavenPath `
        "-Dspring-boot.run.arguments=--server.port=$FrontendPort --server.address=127.0.0.1" `
        -DskipTests `
        spring-boot:run

    if ($LASTEXITCODE -ne 0) {
        throw "Frontend startup failed"
    }

} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1

} finally {
    Set-Location $originalLocation
    Remove-Item Env:TRIPINAJA_BACKEND_URL -ErrorAction SilentlyContinue
}