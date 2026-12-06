$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$docsDirectory = Join-Path $projectRoot "docs"
$html = Join-Path $docsDirectory "informe-tecnico.html"
$pdf = Join-Path $docsDirectory "INFORME-TECNICO-Biblioteca-Universitaria.pdf"
$browser = @(
    "C:\Program Files\Google\Chrome\Application\chrome.exe",
    "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
) | Where-Object { Test-Path $_ } | Select-Object -First 1

if (-not $browser) {
    throw "No se encontró Chrome ni Microsoft Edge para exportar el informe."
}
if (-not (Test-Path $html)) {
    throw "No se encontró el archivo fuente del informe: $html"
}

$profile = Join-Path $env:TEMP ("biblioteca-report-" + [guid]::NewGuid().ToString("N"))
$uri = [System.Uri]::new($html).AbsoluteUri
$arguments = @(
    "--headless=new",
    "--disable-gpu",
    "--no-first-run",
    "--no-pdf-header-footer",
    "--user-data-dir=`"$profile`"",
    "--print-to-pdf=`"$pdf`"",
    "`"$uri`""
)

$process = Start-Process -FilePath $browser -ArgumentList $arguments -Wait -PassThru
if (-not (Test-Path $pdf) -or (Get-Item $pdf).Length -lt 1000) {
    throw "No se pudo generar el PDF. Revisa que el navegador permita impresión headless."
}

Write-Host "Informe PDF generado: $pdf"
