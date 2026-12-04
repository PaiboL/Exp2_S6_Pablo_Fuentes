# Ejecución y evidencia de integración

## Oracle local mediante Docker Desktop

Requisitos: Docker Desktop iniciado con contenedores Linux y recursos suficientes para Oracle y Java. Reservar inicialmente unos 6 GB de memoria para Docker y ajustar según el equipo. Las compilaciones se realizan dentro de las imágenes; para la ejecución básica no se necesita Java ni Angular instalados en Windows.

Desde la raíz, ejecutar los pasos del README. `configurar.ps1` o `configurar.py` crea `.env` con claves nuevas y se niega a sobrescribir una configuración existente. La imagen Oracle crea el usuario BIBLIOTECA y ejecuta `database/01_oracle.sql` únicamente al inicializar un volumen vacío. Hibernate usa `ddl-auto=validate`, sin reemplazar tablas existentes.

Si se conserva el volumen, conservar también `.env`: regenerar claves no modifica las contraseñas que ya tiene Oracle. Nunca adjuntar `.env` a la entrega.

El navegador accede a `http://localhost:8080`. Angular envía `/api/libros` al mismo origen y Nginx reenvía la ruta completa a `http://backend:8080/api/libros`. Dentro de Compose, `backend` y `oracle` son nombres de servicios. `localhost` dentro de un contenedor identificaría ese mismo contenedor.

## Registrar la evidencia que falta

1. Ejecutar `docker compose ps` y guardar la salida: `docker compose ps > evidencias/oracle-contenedores.txt`.
2. Abrir la interfaz y las herramientas del navegador, pestaña Network.
3. Registrar un libro nuevo con un título identificable. Verificar POST 201 y anotar el ID devuelto.
4. Buscar ese ID y comprobar GET 200, incluyendo sus cinco atributos.
5. Editar el título. Verificar PUT 200 y recargar la página para comprobar el cambio desde el backend.
6. Abrir una conexión SQL a localhost:1521/FREEPDB1, usuario BIBLIOTECA y la clave local DB_PASSWORD. Consultar `SELECT id,titulo,autor,anio_publicacion,genero FROM libros WHERE id = ID_OBTENIDO;`, reemplazando ID_OBTENIDO por el número real.
7. Reiniciar Oracle: `docker compose restart oracle`. Esperar a que esté disponible; comprobar `docker compose ps` y repetir GET y SELECT. El registro debe seguir presente.
8. Eliminar desde Angular y comprobar DELETE 204. Repetir GET: debe devolver 404. El SELECT debe quedar sin filas.
9. Ejecutar la colección S6 en Postman y exportar los resultados. Guardar capturas o reportes de los resultados reales, sin mostrar claves.

Como apoyo, `scripts/verificar_oracle.py` automatiza las comprobaciones HTTP, SQL, reinicio y Newman. Su archivo `evidencias/oracle/resultado.json` indica `aprobado: true` solo al finalizar todo correctamente. Un archivo parcial o con false no acredita éxito. También se debe revisar el funcionamiento visual.

## Usar Oracle existente

Ejecutar `database/01_oracle.sql` una vez en un esquema de práctica vacío. Copiar `.env.oracle.example` como `.env.oracle` y completar DB_URL, DB_USER y DB_PASSWORD en el equipo. Iniciar:

```powershell
docker compose --env-file .env.oracle -f compose.oracle.yaml up --build -d --wait --wait-timeout 600
```

Para Autonomous Database que requiera wallet, extraerlo en `wallet/` y usar la URL `jdbc:oracle:thin:@ALIAS?TNS_ADMIN=/opt/oracle/wallet`, sustituyendo ALIAS por uno real de tnsnames.ora. Añadir `-f compose.wallet.yaml` al comando anterior. El wallet debe ser legible por el usuario del contenedor. No se entrega ni publica un wallet. El script de verificación Oracle automatizada está diseñado para el Oracle local del compose principal; con Oracle externo usar Postman y SQL manualmente.

## Práctica sin Oracle

```powershell
docker compose -f compose.demo.yaml up --build -d --wait --wait-timeout 600
```

H2 pierde los cambios al detener el backend. No usarlo como evidencia de persistencia Oracle. Detener primero la otra configuración, porque las variantes utilizan el mismo puerto 8080.

## Desarrollo sin Docker

Requisitos: JDK 21 completo, Node.js 22.12 o posterior compatible con Angular 20, npm, Python para el verificador y Chrome/Chromium para pruebas.

```powershell
cd ms-biblioteca
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
# En otra terminal desde la raíz:
cd frontend
npm ci
npm start
```

Abrir http://localhost:4200. El proxy de desarrollo reenvía `/api` al backend en 127.0.0.1:8080. Para Oracle, definir las variables y activar el perfil oracle. No ejecutar al mismo tiempo Docker y un backend Java ocupando el puerto 8080.

## Diagnóstico

| Problema | Comprobación |
|---|---|
| Oracle demora en iniciar | `docker compose logs --tail=100 oracle`; revisar recursos de Docker Desktop |
| ORA-01017 | Usar las claves con las que se creó el volumen; no regenerarlas sin cambiar la base |
| ORA-00942 o secuencia ausente | Revisar esquema BIBLIOTECA y ejecución inicial del SQL |
| 502 o frontend sin iniciar | `docker compose logs --tail=100 backend`; comprobar readiness y conexión DB |
| Puerto 8080 ocupado | Detener la otra configuración o proceso Java |
| La lista vuelve a tres libros | Comprobar si se inició la variante demo H2 |

No ejecutar `docker compose down -v` para diagnosticar: borra la persistencia del laboratorio.
