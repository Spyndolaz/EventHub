$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot

foreach ($port in 8080, 5173, 4173) {
    Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique |
        ForEach-Object {
            Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue
            Write-Host "Processo $_ encerrado (porta $port)."
        }
}

& (Join-Path $PSScriptRoot 'dev-db.ps1') stop
Write-Host 'Ambiente encerrado.'
