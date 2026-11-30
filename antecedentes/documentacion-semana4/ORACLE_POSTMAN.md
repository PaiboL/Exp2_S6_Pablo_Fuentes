# Validación pendiente: Oracle y Postman

Este procedimiento genera evidencia propia de tu instancia. Los archivos `newman-demo.*` incluidos muestran pruebas automáticas sobre H2; no acreditan Oracle.

## Preparación

1. Utilizar un esquema de práctica vacío. Ejecutar `database/01_oracle.sql` desde SQL Developer o SQLcl con tu usuario Oracle. Revisar tabla `LIBROS` y secuencia `LIBRO_SEQ`.
2. Desde la raíz del proyecto ejecutar `scripts/iniciar-oracle.ps1`. Introducir URL y credenciales localmente. Si usas wallet, conservarlo fuera del repositorio. No compartir la contraseña en el informe.
3. Confirmar que el log informa perfil `oracle`, conexión de Hikari y servidor iniciado. `ddl-auto=validate` detectará inconsistencias del esquema antes de iniciar el servicio.
4. Importar colección Postman y entorno `Biblioteca_oracle.postman_environment.json`. Ajustar `baseUrl` si el puerto cambió. Abrir las pestañas Body y Test Results.

## Comprobación paso a paso

| Solicitud de la colección | Resultado esperado | Evidencia a guardar |
|---|---|---|
| 01 GET estado | 200, servicio `ms-biblioteca` | Respuesta y log de inicio con perfil Oracle |
| 02 GET catálogo | 200, arreglo de libros | Pantalla de Postman |
| 03 POST | 201, ID generado y `Location` | Respuesta con los cinco atributos |
| 04 GET por ID | 200, datos creados | Respuesta y consulta SQL por ese ID |
| 05 PUT | 200, mismo ID, título/año modificados | Respuesta de actualización |
| 06 GET por ID | 200, título actualizado y año 2021 | Respuesta y consulta SQL actualizada |
| Reinicio del microservicio | GET conserva el libro y cambios | Respuesta tras detener e iniciar nuevamente con Oracle |
| 07–12 validaciones | 400 para datos inválidos, 405 para PATCH | JSON de error con `status`, `mensaje`, `path`, `detalles` |
| 13 DELETE | 204, sin cuerpo | Respuesta de eliminación |
| 14 GET eliminado | 404 | Respuesta y SQL sin filas para ese ID |
| 15–16 PUT/DELETE eliminado | 404 | Resultados de pruebas |

Después de la solicitud 03, copiar el ID recibido. Antes de DELETE puedes ejecutar en SQL Developer:

```sql
SELECT SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AS esquema FROM dual;
SELECT id, titulo, autor, anio_publicacion, genero
FROM libros WHERE id = 100; -- reemplazar 100 por el ID realmente recibido
```

Para verificar persistencia: después de 06 detener solo Spring Boot con Ctrl+C, volver a iniciar con Oracle y ejecutar otra vez 06. Debe conservar el dato; este paso no se puede acreditar con H2 en memoria. Continuar después con 07–16. Si usas el Runner para todo el flujo, el libro será eliminado al terminar; hacer primero esta comprobación manual.

En el Runner de Postman seleccionar la colección completa, una iteración y el entorno Oracle. Todos los tests deben pasar. Guardar una captura de los totales y, si tu versión permite exportar resultados, exportarlos como `evidencias/postman-oracle.json`. Una alternativa adicional es el comando Newman del LEEME, que genera `newman-oracle.json`.

Nombres sugeridos para tus archivos reales:

- `oracle-inicio.png` (ocultar host/usuario si contienen datos personales; nunca incluir contraseñas).
- `oracle-post.png`, `oracle-get.png`, `oracle-put.png`, `oracle-delete.png`.
- `oracle-persistencia.png`, `oracle-sql.png`, `oracle-runner.png`.

Anotar fecha y resultado en `ESTADO_ENTREGA.md`, agregar evidencia a Git, publicar cambios y volver a comprimir. Si falla una operación, registrar el resultado observado y corregirla; no marcarla como validada solo porque la aplicación compiló.
