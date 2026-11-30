$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$output = Join-Path $root 'reproduccion'
if (Test-Path $output) { throw 'reproduccion ya existe: muévela antes de ejecutar otra vez.' }
$wrapper = Join-Path $root 'base-biblioteca/mvnw.cmd'
function Invoke-MavenChecked([string[]]$MavenArgs) {
    & $wrapper @MavenArgs
    if ($LASTEXITCODE -ne 0) { throw "Maven terminó con código $LASTEXITCODE" }
}
Push-Location $root
try {
    Invoke-MavenChecked -MavenArgs @('-B','-f',(Join-Path $root 'biblioteca-archetype/pom.xml'),'clean','install')
    New-Item -ItemType Directory -Path $output | Out-Null
    Invoke-MavenChecked -MavenArgs @('-B','org.apache.maven.plugins:maven-archetype-plugin:3.4.1:generate',
        '-DarchetypeGroupId=cl.duoc.biblioteca','-DarchetypeArtifactId=biblioteca-archetype',
        '-DarchetypeVersion=1.0.0','-DgroupId=cl.duoc.verificacion','-DartifactId=ms-biblioteca',
        '-Dversion=1.0.0','-Dpackage=cl.duoc.verificacion.biblioteca','-DarchetypeCatalog=local',
        '-DinteractiveMode=false',"-DoutputDirectory=$output")
    Invoke-MavenChecked -MavenArgs @('-B','-f',(Join-Path $output 'ms-biblioteca/pom.xml'),'clean','verify')
    Write-Host "Proyecto generado y comprobado en $output/ms-biblioteca"
} finally { Pop-Location }
