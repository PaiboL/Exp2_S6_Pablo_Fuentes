# Resultados observados

Comprobaciones realizadas el 16 de noviembre de 2026 en entorno local de desarrollo.

## Maven y JUnit

| Proyecto | Tests | Fallos | Errores | Omitidos |
|---|---:|---:|---:|---:|
| Base | 18 | 0 | 0 | 0 |
| Generado | 18 | 0 | 0 | 0 |
| Generado dentro de la prueba del arquetipo | 18 | 0 | 0 | 0 |

Son los mismos 18 casos ejecutados en distintos contextos; no se presentan como 54 casos distintos. La creación del arquetipo, su instalación y la generación terminaron con BUILD SUCCESS. Los logs completos están numerados 01–05.

El Wrapper descargó y ejecutó Maven 3.9.11 (`08_wrapper.log`). Se comprobó la sintaxis del script Bash; el script PowerShell se revisó pero no se ejecutó en Windows en este entorno. Las instrucciones normales requieren JDK 21 completo. Los argumentos source/target usados por la adaptación local están documentados en el informe.

## Integridad de la generación

- 12 archivos Java de producción y pruebas coinciden con la base después de sustituir el paquete.
- El paquete generado es `cl.duoc.biblioteca.generada`.
- `spring.application.name` cambió a `ms-biblioteca`.
- `${DB_URL}`, `${DB_USER}` y `${DB_PASSWORD}` se conservaron intactas.
- El JAR del arquetipo contiene `.gitignore` y el proyecto generado lo incluye.

## HTTP: colección Postman ejecutada mediante Newman

Perfil observado: `demo`. Base de datos: H2 2.3.232 en memoria. Servidor real iniciado en `127.0.0.1:18084`. Puerto predeterminado para el estudiante: 8080.

Resultado: 16 solicitudes, 34 aserciones, 0 fallos. Archivo fuente: `newman-demo.json`; salida legible: `07_newman_demo.log`; inicio y cierre del servidor: `06_runtime_demo.log`.

| Solicitud | HTTP observado | Aserciones aprobadas |
|---|---:|---:|
| 01 Estado del microservicio | 200 | 2 |
| 02 GET catálogo | 200 | 2 |
| 03 POST registrar libro | 201 | 3 |
| 04 GET por ID creado | 200 | 2 |
| 05 PUT modificar libro | 200 | 2 |
| 06 GET comprueba actualización | 200 | 2 |
| 07 POST rechaza campos vacíos | 400 | 3 |
| 08 POST rechaza año futuro | 400 | 2 |
| 09 POST rechaza año decimal | 400 | 2 |
| 10 GET rechaza ID inválido | 400 | 2 |
| 11 GET rechaza ID cero | 400 | 2 |
| 12 PATCH conserva estado 405 | 405 | 2 |
| 13 DELETE libro creado | 204 | 2 |
| 14 GET confirma eliminación | 404 | 2 |
| 15 PUT inexistente | 404 | 2 |
| 16 DELETE inexistente | 404 | 2 |

## Respuestas reales seleccionadas

Estos cuerpos proceden del reporte Newman de H2; no son capturas ni evidencia Oracle.

### 03 POST registrar libro

```json
{
  "id": 100,
  "titulo": "Biblioteca S4 - prueba Postman",
  "autor": "Autor de prueba",
  "anioPublicacion": 2020,
  "genero": "Ensayo"
}
```

### 06 GET comprueba actualización

```json
{
  "id": 100,
  "titulo": "Biblioteca S4 - actualizado",
  "autor": "Autor de prueba",
  "anioPublicacion": 2021,
  "genero": "Ensayo"
}
```

### 07 POST rechaza campos vacíos

```json
{
  "timestamp": "2026-11-16T16:16:59.311237391Z",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Revisa los campos del libro.",
  "path": "/api/libros",
  "detalles": {
    "anioPublicacion": "must not be null",
    "titulo": "must not be blank",
    "genero": "must not be blank",
    "autor": "must not be blank"
  }
}
```

### 14 GET confirma eliminación

```json
{
  "timestamp": "2026-11-16T16:16:59.446593747Z",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Libro no encontrado",
  "path": "/api/libros/100",
  "detalles": {}
}
```

## Verificaciones que siguen pendientes

No se ha realizado conexión Oracle, consulta SQL real contra Oracle, persistencia tras reiniciar con Oracle, ejecución en la interfaz gráfica de Postman ni publicación remota Git. No se incluye una URL ficticia. El procedimiento para completar estas comprobaciones está en `documentacion/ORACLE_POSTMAN.md` y `LEEME.md`.
