"""Normaliza la salida real de create-from-project. Ejecutar desde cualquier directorio."""
from pathlib import Path
import shutil
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
base = root / 'base-biblioteca'
source = base / 'target/generated-sources/archetype'
target = root / 'biblioteca-archetype'
if not source.is_dir():
    raise SystemExit('Primero ejecuta create-from-project en base-biblioteca.')
if target.exists():
    raise SystemExit('biblioteca-archetype ya existe. Mueve la copia anterior antes de recrearla.')
shutil.copytree(source, target, ignore=shutil.ignore_patterns('target'))
(target / 'pom.xml').write_text('''<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>cl.duoc.biblioteca</groupId>
  <artifactId>biblioteca-archetype</artifactId>
  <version>1.0.0</version>
  <packaging>maven-archetype</packaging>
  <name>Arquetipo Biblioteca - Semana 4</name>
  <description>Plantilla propia: CRUD de libros, Oracle, manejo centralizado de errores y Builder.</description>
  <properties><project.build.sourceEncoding>UTF-8</project.build.sourceEncoding></properties>
  <build><extensions><extension>
    <groupId>org.apache.maven.archetype</groupId>
    <artifactId>archetype-packaging</artifactId>
    <version>3.4.1</version>
  </extension></extensions><plugins><plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-resources-plugin</artifactId>
    <version>3.3.1</version>
    <configuration><addDefaultExcludes>false</addDefaultExcludes></configuration>
  </plugin><plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-archetype-plugin</artifactId>
    <version>3.4.1</version>
    <configuration><useDefaultExcludes>false</useDefaultExcludes></configuration>
  </plugin></plugins></build>
</project>
''', encoding='utf-8')
metadata=target/'src/main/resources/META-INF/maven/archetype-metadata.xml'
metadata.write_text(metadata.read_text().replace('name="base-biblioteca"','name="biblioteca-archetype"'),encoding='utf-8')
for name in ['mvnw','mvnw.cmd','.mvn/wrapper/maven-wrapper.properties']:
    dest=target/name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(base/name,dest)
template=target/'src/main/resources/archetype-resources'
shutil.copy2(base/'.gitignore',template/'.gitignore')
# La prueba del arquetipo genera otro paquete y compila toda la aplicación.
it=target/'src/test/resources/projects/basic'
(it/'archetype.properties').write_text('groupId=cl.duoc.validacion\nartifactId=biblioteca-prueba\nversion=1.0.0\npackage=cl.duoc.validacion.prueba\n',encoding='utf-8')
(it/'goal.txt').write_text('verify\n',encoding='utf-8')
ET.parse(metadata)
print('Arquetipo normalizado:',target)
