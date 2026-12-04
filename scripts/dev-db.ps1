param(
    [ValidateSet('start', 'stop', 'status', 'reset')]
    [string]$Action = 'start',
    [int]$Port = 55432,
    [string]$Database = 'eventhub'
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
$LocalDir = Join-Path $Root '.local'
$DataDir = Join-Path $LocalDir 'pgdata'
$LogFile = Join-Path $LocalDir 'postgres.log'

function Find-PostgresBin {
    $candidates = @()
    if ($env:POSTGRES_BIN) {
        $candidates += $env:POSTGRES_BIN
    }

    $pgCtlCommand = Get-Command 'pg_ctl.exe' -ErrorAction SilentlyContinue
    if ($pgCtlCommand) {
        $candidates += (Split-Path -Parent $pgCtlCommand.Source)
    }

    $candidates += @(
        'C:\Program Files\PostgreSQL\18\bin',
        'C:\Program Files\PostgreSQL\17\bin',
        'C:\Program Files\PostgreSQL\16\bin',
        'C:\Program Files\PostgreSQL\15\bin',
        'C:\Program Files\PostgreSQL\14\bin'
    )

    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path (Join-Path $candidate 'pg_ctl.exe'))) {
            return $candidate
        }
    }

    throw 'PostgreSQL nao encontrado. Instale o PostgreSQL ou defina POSTGRES_BIN com a pasta bin.'
}

$PgBin = Find-PostgresBin
$PgCtl = Join-Path $PgBin 'pg_ctl.exe'
$InitDb = Join-Path $PgBin 'initdb.exe'
$PgIsReady = Join-Path $PgBin 'pg_isready.exe'
$Createdb = Join-Path $PgBin 'createdb.exe'
$Psql = Join-Path $PgBin 'psql.exe'

function Test-Ready {
    & $PgIsReady -h 127.0.0.1 -p $Port -q 2>$null
    return ($LASTEXITCODE -eq 0)
}

function Initialize-Cluster {
    if (Test-Path (Join-Path $DataDir 'PG_VERSION')) {
        return
    }

    New-Item -ItemType Directory -Force -Path $LocalDir | Out-Null
    & $InitDb -D $DataDir -U postgres --auth=trust --encoding=UTF8 --locale=C | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw 'Falha ao inicializar o cluster PostgreSQL do projeto.'
    }
}

function Ensure-Database {
    $exists = & $Psql -h 127.0.0.1 -p $Port -U postgres -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = '$Database'" 2>$null
    if ($exists -ne '1') {
        & $Createdb -h 127.0.0.1 -p $Port -U postgres $Database | Out-Null
        if ($LASTEXITCODE -ne 0) {
            throw "Falha ao criar o banco $Database."
        }
    }
}

function Start-Cluster {
    Initialize-Cluster

    if (Test-Ready) {
        Write-Host "PostgreSQL ja esta rodando na porta $Port."
    }
    else {
        & $PgCtl -D $DataDir -o "-p $Port" -l $LogFile start
        for ($attempt = 0; $attempt -lt 40; $attempt++) {
            if (Test-Ready) {
                break
            }
            Start-Sleep -Milliseconds 500
        }
        if (-not (Test-Ready)) {
            throw "PostgreSQL nao iniciou. Veja o log em $LogFile."
        }
    }

    Ensure-Database
    Write-Host "Banco pronto: jdbc:postgresql://127.0.0.1:$Port/$Database (usuario postgres, sem senha)."
}

function Stop-Cluster {
    if (Test-Ready) {
        & $PgCtl -D $DataDir stop -m fast | Out-Null
        Write-Host "PostgreSQL do projeto parado."
    }
    else {
        Write-Host 'PostgreSQL do projeto nao esta rodando.'
    }
}

switch ($Action) {
    'start' {
        Start-Cluster
    }
    'stop' {
        Stop-Cluster
    }
    'status' {
        if (Test-Ready) {
            Write-Host "PostgreSQL rodando na porta $Port."
            & $Psql -h 127.0.0.1 -p $Port -U postgres -d postgres -tAc "SELECT datname FROM pg_database WHERE datname = '$Database'" 2>$null
        }
        else {
            Write-Host "PostgreSQL do projeto parado (porta $Port)."
        }
    }
    'reset' {
        if (Test-Ready) {
            Stop-Cluster
        }
        if (Test-Path $DataDir) {
            Remove-Item $DataDir -Recurse -Force
        }
        Start-Cluster
    }
}
