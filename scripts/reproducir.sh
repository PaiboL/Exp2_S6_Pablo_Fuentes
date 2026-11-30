#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
output="$root/reproduccion"
if [ -e "$output" ]; then echo 'reproduccion ya existe: muévela antes de ejecutar otra vez.' >&2; exit 1; fi
wrapper="$root/base-biblioteca/mvnw"
chmod +x "$wrapper"
cd "$root"
"$wrapper" -B -f "$root/biblioteca-archetype/pom.xml" clean install
mkdir "$output"
"$wrapper" -B org.apache.maven.plugins:maven-archetype-plugin:3.4.1:generate \
  -DarchetypeGroupId=cl.duoc.biblioteca -DarchetypeArtifactId=biblioteca-archetype \
  -DarchetypeVersion=1.0.0 -DgroupId=cl.duoc.verificacion -DartifactId=ms-biblioteca \
  -Dversion=1.0.0 -Dpackage=cl.duoc.verificacion.biblioteca -DarchetypeCatalog=local \
  -DinteractiveMode=false "-DoutputDirectory=$output"
"$wrapper" -B -f "$output/ms-biblioteca/pom.xml" clean verify
printf 'Proyecto generado y comprobado en %s/ms-biblioteca\n' "$output"
