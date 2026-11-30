# Formativa 4 — Implementando lineamientos empresariales

Pablo Fuentes · Desarrollo Full Stack III · DSY2205 · Semana 4

## Estado de la entrega

Se incluye una base Spring Boot de Biblioteca, un arquetipo Maven propio creado realmente mediante `create-from-project`, el proyecto generado desde ese arquetipo, el patrón Builder, SQL Oracle, colección Postman y evidencia automatizada.

Antes de entregar en el AVA quedan dos verificaciones externas: ejecutar el CRUD contra tu instancia Oracle y publicar el repositorio para incorporar su URL directa. No se incluyen credenciales ni se afirma que estas dos acciones estén realizadas. El backend de la entrega anterior se utiliza como punto de partida; no existe un microservicio original de semana 1 disponible. Esta reconstrucción no demuestra retrospectivamente esa continuidad.

## Contenido

| Ruta | Función |
|---|---|
| `base-biblioteca/` | Proyecto base con capas, CRUD, Builder y pruebas |
| `biblioteca-archetype/` | Arquetipo instalable `cl.duoc.biblioteca:biblioteca-archetype:1.0.0` |
| `ms-biblioteca/` | Microservicio generado; paquete `cl.duoc.biblioteca.generada` |
| `database/01_oracle.sql` | Tabla, secuencia y tres libros iniciales |
| `postman/` | Colección de 16 solicitudes y entornos demo / Oracle |
| `evidencias/` | Registros Maven, ejecución HTTP y resultados Newman |
| `documentacion/INFORME.md` | Arquitectura, patrón, trazabilidad y límites |
| `documentacion/ORACLE_POSTMAN.md` | Procedimiento de validación Oracle con Postman |
| `scripts/` | Reproducción y normalización del arquetipo |
| `repositorio.bundle` | Repositorio Git recuperable con historial real |

## Requisitos

JDK 21 completo (no solamente JRE), Git y conexión a Internet para descargar dependencias. Maven 3.9.11 se obtiene mediante el Wrapper incluido. Spring Boot está fijado en 3.5.7 y el plugin de arquetipos en 3.4.1. Se conserva esta versión de Spring Boot de la base anterior; no se requiere copiar la versión del ejemplo del docente. Para Oracle: instancia accesible, esquema de práctica y permisos para crear tabla/secuencia. Para visualizar resultados: Postman. Python 3 se necesita solo si se repite la conversión inicial y su normalización.

Comprueba `java -version` y `javac -version`. Ambos deben indicar Java 21 y `JAVA_HOME` debe apuntar al JDK. Los comandos siguientes se ejecutan en PowerShell, desde la carpeta extraída `Formativa_DSY2205_S4`.

## 1. Ejecutar inmediatamente en modo demostración

```powershell
Set-Location ms-biblioteca
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Abrir `http://localhost:8080/api/estado` y `http://localhost:8080/api/libros`. El primer endpoint identifica el servicio como `ms-biblioteca`.

El perfil `demo` usa H2 en memoria; los datos se pierden al detener el proceso. Sirve para probar funcionalidad y no acredita el requisito Oracle. No ejecutar dos microservicios simultáneamente en el mismo puerto. Para cambiarlo, establecer `$env:PORT="8081"` y actualizar `baseUrl` en Postman.

En Linux/macOS, usar `chmod +x mvnw` y `./mvnw` en lugar de `.\mvnw.cmd`.

## 2. Ejecutar con Oracle

1. Ejecutar `database/01_oracle.sql` una sola vez en un esquema de práctica vacío. Si la tabla o la secuencia ya existen, revisar su estructura; el script no las elimina.
2. Desde la raíz, iniciar `scripts/iniciar-oracle.ps1`. Solicita la URL JDBC y las credenciales en la terminal local. No las guardes en Git.
3. Importar la colección y el entorno Oracle de `postman/`. Ejecutar las solicitudes en orden y guardar la evidencia siguiendo `documentacion/ORACLE_POSTMAN.md`.

También se puede iniciar manualmente:

```powershell
$env:DB_URL = Read-Host "URL JDBC Oracle"
$cred = Get-Credential -Message "Credenciales de tu esquema Oracle"
$env:DB_USER = $cred.UserName
$env:DB_PASSWORD = $cred.GetNetworkCredential().Password
Set-Location ms-biblioteca
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=oracle"
```

Ejemplo de formato de URL, que debes ajustar a tu servidor: `jdbc:oracle:thin:@//localhost:1521/FREEPDB1`. Para Autonomous Database, utilizar el alias y `TNS_ADMIN` del wallet local conforme a la configuración de tu instancia. No se incluye un wallet.

Oracle es el perfil predeterminado. `ddl-auto=validate` verifica el esquema existente y no crea ni elimina tablas. Las variables `DB_URL`, `DB_USER` y `DB_PASSWORD` se evalúan al ejecutar Spring; no se reemplazan al generar el arquetipo.

## 3. Demostrar reutilización del arquetipo

Desde la raíz:

```powershell
.\scripts\reproducir.ps1
```

Instala el arquetipo, genera otra copia en `reproduccion/ms-biblioteca` con un paquete nuevo y ejecuta sus pruebas. Se detiene ante cualquier error y no sobrescribe una reproducción anterior. Alternativa Linux/macOS: `bash scripts/reproducir.sh`.

Comandos centrales realizados para construir la entrega:

```powershell
Set-Location base-biblioteca
.\mvnw.cmd clean verify
.\mvnw.cmd org.apache.maven.plugins:maven-archetype-plugin:3.4.1:create-from-project "-DpackageName=cl.duoc.biblioteca.base" "-Darchetype.keepParent=true"
Set-Location ..
# Solo al recrear el arquetipo desde cero: la carpeta destino no debe existir.
python scripts/preparar_arquetipo.py
Set-Location biblioteca-archetype
.\mvnw.cmd clean install
Set-Location ..
# Solo si ms-biblioteca no existe; para otra copia usar el script reproducir.
.\base-biblioteca\mvnw.cmd -B org.apache.maven.plugins:maven-archetype-plugin:3.4.1:generate "-DarchetypeGroupId=cl.duoc.biblioteca" "-DarchetypeArtifactId=biblioteca-archetype" "-DarchetypeVersion=1.0.0" "-DgroupId=cl.duoc.biblioteca.generada" "-DartifactId=ms-biblioteca" "-Dversion=1.0.0" "-Dpackage=cl.duoc.biblioteca.generada" "-DarchetypeCatalog=local" "-DinteractiveMode=false" "-DoutputDirectory=."
Set-Location ms-biblioteca
.\mvnw.cmd clean verify
```

`preparar_arquetipo.py` conserva la salida de Maven, le asigna coordenadas propias, elimina metadatos heredados que podrían atribuir erróneamente el proyecto a Spring, restaura `.gitignore`, añade el Wrapper y configura la prueba de generación. La plantilla incluye el Builder y sus tests. No es una copia manual presentada como generación.

## 4. Probar con Postman / Newman

Importar `postman/Biblioteca_S4.postman_collection.json` y el entorno correspondiente. `baseUrl` termina en el puerto, sin `/api`. El perfil de base de datos se elige al iniciar Spring Boot; cambiar de entorno en Postman no cambia la base de datos del servidor.

La colección registra un libro, guarda su ID automáticamente en `libroId`, consulta, modifica, vuelve a consultar, valida errores y elimina exclusivamente el libro creado durante la prueba. No ejecutar la colección sobre datos de producción. Para comprobar persistencia después de reiniciar Oracle/API, seguir el procedimiento manual antes de la solicitud 13.

Newman opcional, con Node.js instalado y el servidor iniciado:

```powershell
npx --yes newman@6.2.1 run postman/Biblioteca_S4.postman_collection.json -e postman/Biblioteca_oracle.postman_environment.json -r cli,json --reporter-json-export evidencias/newman-oracle.json
```

El reporte incluido `newman-demo.json` corresponde exclusivamente a H2. No renombrarlo como evidencia Oracle.

## 5. Git y URL directa para el AVA

El ZIP incluye `.git` y `repositorio.bundle`. Si tu descompresor omitió `.git`, recupera el historial desde una carpeta externa:

```powershell
git clone "RUTA_EXTRAIDA/Formativa_DSY2205_S4/repositorio.bundle" biblioteca-s4
Set-Location biblioteca-s4
```

Los commits iniciales usan un autor técnico explícito, `Asistente de desarrollo`; no se simula autoría ni un historial de semanas anteriores. Configura tu nombre y correo para tus próximos cambios:

```powershell
git config user.name "Pablo Fuentes"
git config user.email "TU_CORREO_GIT"
git switch -c feature/validacion-oracle
# Ejecutar Oracle/Postman, agregar evidencia y actualizar documentacion/ESTADO_ENTREGA.md.
git add evidencias documentacion/ESTADO_ENTREGA.md
git commit -m "test: validar CRUD con Oracle y Postman"
git switch main
git merge --no-ff feature/validacion-oracle
```

Crear un repositorio vacío en tu proveedor Git. Usar su URL real; no se ha creado un repositorio remoto durante esta preparación.

```powershell
$url = Read-Host "URL real del repositorio Git"
git remote add origin $url
git push -u origin main
git remote get-url origin
```

Si `origin` ya existe, revisar `git remote -v` antes de cambiarlo. Copiar la URL directa del repositorio en `documentacion/ESTADO_ENTREGA.md` y en el AVA, verificar permisos de lectura para el docente y subir el ZIP actualizado. No basta con entregar un enlace a la página de inicio de GitHub.

## Problemas habituales

| Síntoma | Revisión |
|---|---|
| `release version 21 not supported` | Instalar JDK 21 completo y verificar `JAVA_HOME` |
| `DB_URL` no resuelta | Definir variables Oracle o activar explícitamente `demo` |
| `ORA-00942` o falta `LIBRO_SEQ` | Ejecutar SQL con el mismo usuario/esquema usado por Spring |
| `ORA-01017` | Revisar credenciales en la terminal local |
| Puerto ocupado | Detener la otra instancia o cambiar `PORT` y `baseUrl` |
| Arquetipo no encontrado | Ejecutar `clean install` en `biblioteca-archetype` y usar catálogo local |
| `ms-biblioteca already exists` | Usar la carpeta de reproducción, sin sobrescribir el proyecto entregado |

La guía del docente y los ejemplos S4A se usaron para orientar el proceso. La lógica Biblioteca proviene de la base previa de este trabajo, adaptada para esta actividad. No se incluye código de DuocPlay ni los materiales docentes completos dentro del ZIP.
