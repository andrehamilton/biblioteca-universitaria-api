$ErrorActionPreference = "Stop"

$postgresRoot = "C:\Program Files\PostgreSQL"
$pgDump = Get-ChildItem -Path $postgresRoot -Directory -ErrorAction SilentlyContinue |
    Sort-Object { [version]($_.Name -replace '[^0-9.]', '') } -Descending |
    ForEach-Object {
        $candidate = Join-Path $_.FullName "bin\pg_dump.exe"
        if (Test-Path $candidate) { $candidate }
    } |
    Select-Object -First 1

if (-not $pgDump) {
    throw "No se encontró pg_dump.exe en $postgresRoot. Verifica la instalación de PostgreSQL."
}

$projectRoot = Split-Path -Parent $PSScriptRoot
$outputDirectory = Join-Path $projectRoot "database"
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$outputFile = Join-Path $outputDirectory "biblioteca-$timestamp.sql"

Write-Host "Se exportará la base biblioteca del servidor local en el puerto 5432."
Write-Host "pg_dump solicitará la contraseña de PostgreSQL; no se guardará en el archivo."
& $pgDump --host localhost --port 5432 --username postgres --dbname biblioteca `
    --no-owner --no-acl --format=plain --file $outputFile --password

if ($LASTEXITCODE -ne 0) {
    Remove-Item -LiteralPath $outputFile -ErrorAction SilentlyContinue
    throw "pg_dump terminó con el código $LASTEXITCODE. Revisa el puerto, usuario y contraseña."
}

Write-Host "Respaldo SQL creado correctamente: $outputFile"
