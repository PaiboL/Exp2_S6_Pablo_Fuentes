$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$dbUrl = Read-Host 'URL JDBC de Oracle'
if (-not $dbUrl.StartsWith('jdbc:oracle:')) { throw 'La URL debe comenzar con jdbc:oracle:' }
$cred = Get-Credential -Message 'Credenciales de tu esquema Oracle'
if ($null -eq $cred) { throw 'No se ingresaron credenciales.' }
$prevUrl=$env:DB_URL; $prevUser=$env:DB_USER; $prevPassword=$env:DB_PASSWORD
try {
    $env:DB_URL=$dbUrl; $env:DB_USER=$cred.UserName
    $env:DB_PASSWORD=$cred.GetNetworkCredential().Password
    Push-Location (Join-Path $root 'ms-biblioteca')
    try {
        & .\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=oracle'
        if ($LASTEXITCODE -ne 0) { throw 'El microservicio terminó con error; revisa el registro.' }
    } finally { Pop-Location }
} finally {
    $env:DB_URL=$prevUrl; $env:DB_USER=$prevUser; $env:DB_PASSWORD=$prevPassword
    $cred=$null
}
