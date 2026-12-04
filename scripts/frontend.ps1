$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
$Frontend = Join-Path $Root 'frontend'

if (-not (Test-Path (Join-Path $Frontend '.env'))) {
    Copy-Item (Join-Path $Frontend '.env.example') (Join-Path $Frontend '.env')
    Write-Host 'Arquivo frontend/.env criado a partir de frontend/.env.example.'
}

Set-Location $Frontend
npm run dev
