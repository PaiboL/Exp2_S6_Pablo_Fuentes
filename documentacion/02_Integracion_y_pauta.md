# Integración y correspondencia con la pauta

## Continuidad comprobable

Se conserva el microservicio de Semana 4 en su paquete `cl.duoc.biblioteca.generada` y el arquetipo `cl.duoc.biblioteca:biblioteca-archetype:1.0.0`. En el servicio solo se agrega Actuator y su configuración de disponibilidad; los controladores CRUD, la entidad Libro, repositorio, reglas de negocio y Builder se mantienen. El frontend procede de Semana 3; se ajustan el texto de conexión, la identificación de la semana y el proxy.

`antecedentes/origen-sha256.json` registra las huellas de los archivos anteriores, y `evidencias/07_continuidad.json` identifica cuáles cambiaron. Se conserva la historia Git real de S4 en el bundle. La documentación histórica conserva las fechas y pendientes originales, sin presentarlos como resultados de esta semana.

## Flujo de cada operación

| Acción Angular | Método y ruta | Respuesta esperada |
|---|---|---|
| Actualizar catálogo | GET /api/libros | 200 y lista JSON |
| Consultar o editar por ID | GET /api/libros/{id} | 200 y libro, o 404 |
| Registrar | POST /api/libros | 201, Location y libro con ID |
| Guardar cambios | PUT /api/libros/{id} | 200 y libro actualizado |
| Confirmar eliminación | DELETE /api/libros/{id} | 204 sin cuerpo |

AppComponent utiliza BibliotecaFacade. La fachada coordina datos, carga y mensajes; LibrosApiService concentra HttpClient. La vista usa formularios reactivos y LibroListaComponent recibe datos y emite acciones. En el backend, Controller delega en Service y Repository; JPA persiste en Oracle. ApiError emplea Builder, y el manejador devuelve el código HTTP correspondiente además del JSON.

La ruta relativa `/api/libros` es la misma para todas las operaciones. En desarrollo se resuelve mediante el proxy Angular; en Docker mediante Nginx. Esto evita incorporar una IP de contenedor o credenciales en JavaScript y no requiere habilitar CORS globalmente.

## Pauta

| Criterio | Implementación | Verificación y límite |
|---|---|---|
| Git | Historial, rama feature/integracion-s6 y publicación de entrega | https://github.com/PaiboL/Exp2_S6_Pablo_Fuentes/tree/entrega-dsy2205-s6 |
| Arquetipo propio | Base y biblioteca-archetype de S4 | Instalación y generación de proyecto de prueba ejecutadas en S6 |
| Patrón Angular | BibliotecaFacade y servicio HTTP separado | 8 pruebas Jasmine y CRUD visual |
| Integración en Docker | Dockerfiles, Nginx y Compose con dependencias saludables | Configuración preparada; ejecución Docker pendiente |
| Oracle y Postman | Perfil oracle, SQL, colección S6 y verificador | 34 aserciones ejecutadas con H2; validación Oracle pendiente |

El estudiante confirmó que se admite Docker Desktop local para esta semana. Esto define el alcance de la ejecución prevista; no convierte una configuración sin ejecutar en evidencia aprobada. No se asigna CL anticipadamente a Docker u Oracle.

## Reutilizar el arquetipo

Ejecutar `scripts/reproducir.ps1` en Windows o `bash scripts/reproducir.sh` en Linux/macOS. Instala el arquetipo, genera un proyecto con paquete nuevo en `reproduccion/ms-biblioteca` y ejecuta sus pruebas. Se detiene si la carpeta ya existe. El proyecto generado conserva el CRUD y Builder; los Dockerfiles y la configuración Actuator se incorporaron al servicio integrado después de la generación.

## Fuentes técnicas

- Docker Compose, red y nombres de servicio: https://docs.docker.com/compose/how-tos/networking/
- Docker Build Cloud: https://docs.docker.com/build-cloud/
- Imagen Oracle Free y scripts de inicio: https://github.com/gvenzl/oci-oracle-free
- Angular HttpClient: https://angular.dev/guide/http

El enlace Docker Build Cloud de la guía corresponde a compilación remota de imágenes, no a una prueba de que la aplicación esté hospedada. En esta actividad se prepara ejecución local conforme a la aclaración del estudiante.
