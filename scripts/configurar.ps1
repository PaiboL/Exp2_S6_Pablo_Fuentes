$ErrorActionPreference = 'Stop'
$destino = Join-Path $PSScriptRoot '../.env'
if (Test-Path $destino) { throw '.env ya existe; se conserva sin cambios.' }
function Nueva-Clave {
  $bytes = New-Object byte[] 12
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
  return 'BibA9' + ([BitConverter]::ToString($bytes).Replace('-',''))
}
$lineas = @("ORACLE_PASSWORD=$(Nueva-Clave)", "DB_PASSWORD=$(Nueva-Clave)")
[IO.File]::WriteAllLines([IO.Path]::GetFullPath($destino), $lineas, [Text.Encoding]::ASCII)
Write-Host 'Configuración creada. Ejecuta docker compose up --build -d'
