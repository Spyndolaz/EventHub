param(
    [switch]$NoFrontend,
    [switch]$NoBrowser
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot

& (Join-Path $PSScriptRoot 'dev-db.ps1') start

if (-not (Test-Path (Join-Path $Root '.env'))) {
    Copy-Item (Join-Path $Root '.env.example') (Join-Path $Root '.env')
    Write-Host 'Arquivo .env criado a partir de .env.example.'
}

if (-not (Test-Path (Join-Path $Root 'frontend\.env'))) {
    Copy-Item (Join-Path $Root 'frontend\.env.example') (Join-Path $Root 'frontend\.env')
    Write-Host 'Arquivo frontend/.env criado a partir de frontend/.env.example.'
}

$backendScript = Join-Path $PSScriptRoot 'backend.ps1'
$frontendScript = Join-Path $PSScriptRoot 'frontend.ps1'

Write-Host 'Abrindo o backend em uma nova janela...'
Start-Process -FilePath 'powershell.exe' `
    -ArgumentList @('-NoExit', '-NoLogo', '-ExecutionPolicy', 'Bypass', '-File', $backendScript) `
    -WorkingDirectory $Root

Write-Host 'Aguardando o backend responder...'
$ready = $false
for ($attempt = 0; $attempt -lt 60; $attempt++) {
    try {
        $response = Invoke-WebRequest -Uri 'http://localhost:8080/actuator/health' -TimeoutSec 2 -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            $ready = $true
            break
        }
    }
    catch {
        # Backend ainda subindo.
    }
    Start-Sleep -Seconds 1
}

if ($ready) {
    Write-Host 'Backend disponivel em http://localhost:8080.'
}
else {
    Write-Warning 'O backend ainda nao respondeu. Veja a janela do backend e o log .local/postgres.log.'
}

if (-not $NoFrontend) {
    Write-Host 'Abrindo o frontend em uma nova janela...'
    Start-Process -FilePath 'powershell.exe' `
        -ArgumentList @('-NoExit', '-NoLogo', '-ExecutionPolicy', 'Bypass', '-File', $frontendScript) `
        -WorkingDirectory $Root

    if (-not $NoBrowser) {
        Start-Sleep -Seconds 3
        Start-Process 'http://localhost:5173'
    }
}

Write-Host ''
Write-Host 'EventHub em execucao:'
Write-Host '  Frontend: http://localhost:5173'
Write-Host '  API:      http://localhost:8080/api/v1'
Write-Host '  Swagger:  http://localhost:8080/swagger-ui.html'
Write-Host ''
Write-Host 'Para encerrar tudo use: .\scripts\stop-dev.ps1'
