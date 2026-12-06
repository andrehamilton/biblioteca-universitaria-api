param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$AdminEmail = "admin@biblioteca.edu"
)

$ErrorActionPreference = "Stop"
$BaseUrl = $BaseUrl.TrimEnd("/")
$password = Read-Host "Contraseña de la cuenta administradora" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)

try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
    $loginBody = @{ email = $AdminEmail; password = $plainPassword } | ConvertTo-Json -Compress
    $login = Invoke-RestMethod -Uri "$BaseUrl/api/auth/login" -Method Post `
        -ContentType "application/json" -Body $loginBody
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    $plainPassword = $null
    $loginBody = $null
}

if (-not $login.token) {
    throw "El inicio de sesión no devolvió un JWT."
}

$headers = @{ Authorization = "Bearer $($login.token)" }
$books = Invoke-RestMethod -Uri "$BaseUrl/api/libros" -Method Get
$users = Invoke-RestMethod -Uri "$BaseUrl/api/usuarios" -Method Get -Headers $headers
$loans = Invoke-RestMethod -Uri "$BaseUrl/api/prestamos" -Method Get -Headers $headers

$unauthorizedStatus = $null
try {
    Invoke-WebRequest -Uri "$BaseUrl/api/prestamos" -Method Get -UseBasicParsing | Out-Null
} catch {
    if ($_.Exception.Response) {
        $unauthorizedStatus = [int]$_.Exception.Response.StatusCode
    } else {
        throw
    }
}

$result = [ordered]@{
    fecha = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss zzz")
    baseUrl = $BaseUrl
    pruebas = @(
        [ordered]@{ endpoint = "POST /api/auth/login"; status = 200; detalle = "JWT emitido; token omitido" },
        [ordered]@{ endpoint = "GET /api/libros"; status = 200; cantidad = @($books).Count },
        [ordered]@{ endpoint = "GET /api/usuarios"; status = 200; cantidad = @($users).Count },
        [ordered]@{
            endpoint = "GET /api/prestamos"
            status = 200
            cantidad = @($loans).Count
            estados = @($loans | Group-Object estado | ForEach-Object {
                @{ estado = $_.Name; cantidad = $_.Count }
            })
        },
        [ordered]@{ endpoint = "GET /api/prestamos sin token"; status = $unauthorizedStatus; detalle = "Acceso rechazado esperado" }
    )
}

$projectRoot = Split-Path -Parent $PSScriptRoot
$output = Join-Path $projectRoot "docs\evidencias-api.json"
$result | ConvertTo-Json -Depth 8 | Set-Content -Path $output -Encoding UTF8
Write-Host "Evidencia sanitizada guardada en: $output"
Write-Host "No se guardaron JWT, contraseñas, hashes ni respuestas personales."
