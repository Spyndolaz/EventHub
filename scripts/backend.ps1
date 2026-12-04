$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

if (-not (Test-Path (Join-Path $Root '.env'))) {
    Copy-Item (Join-Path $Root '.env.example') (Join-Path $Root '.env')
    Write-Host 'Arquivo .env criado a partir de .env.example.'
}

& (Join-Path $Root 'mvnw.cmd') spring-boot:run '-Dspring-boot.run.profiles=dev'
