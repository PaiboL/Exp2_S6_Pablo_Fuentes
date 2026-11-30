# Informe técnico — Formativa 4

Pablo Fuentes · DSY2205 · Implementando lineamientos empresariales

## Objetivo y procedencia

Construir un arquetipo Maven reutilizable para generar un microservicio de Biblioteca con CRUD, configuración Oracle y un patrón de diseño aplicado a un problema concreto. Se retoma el backend complementario de la entrega anterior y se reorganiza como una base propia para esta semana. No se presenta como recuperación del microservicio de semana 1, puesto que ese proyecto no estaba disponible.

## Arquitectura

| Capa | Clases | Responsabilidad |
|---|---|---|
| Entrada HTTP | `LibroController`, `EstadoController` | Exponer las rutas y sus estados HTTP |
| Aplicación | `LibroService` | Reglas del libro, transacciones y coordinación del repositorio |
| Persistencia | `LibroRepository`, `Libro` | Consultas JPA y mapeo de tabla/secuencia |
| Contratos | `LibroRequest`, `ApiError` | Validar entradas y representar errores |
| Manejo transversal | `ApiExceptionHandler` | Traducir excepciones a respuestas HTTP coherentes |

La inyección se realiza por constructor. El controlador no construye conexiones SQL ni accede directamente al repositorio. El servicio tiene operaciones transaccionales, con lectura sola para consultas. Oracle se configura por variables de entorno. H2 se reserva al perfil explícito `demo` y a los tests automatizados.

## Patrón Builder

`ApiError` es un record inmutable con un Builder interno. El manejador central construye la respuesta con llamadas encadenadas:

```java
ApiError.builder()
    .status(status.value())
    .error(http.getReasonPhrase())
    .mensaje(mensaje)
    .path(path)
    .detalles(detalles)
    .build();
```

Este fragmento ilustra el uso del patrón; el código completo incluye la resolución segura del estado. El Builder proporciona valores predeterminados para fecha y detalles, valida campos obligatorios y limita el estado a 400–599. El mapa de detalles se copia de forma defensiva. Construir otro error no modifica el anterior.

Se eligió Builder porque los errores comparten campos obligatorios y un detalle variable de validación. Centraliza su construcción y evita llamadas con varios argumentos de texto poco distinguibles. No decide el protocolo: `ResponseEntity` establece el estado HTTP efectivo. Los tests comprueban, por ejemplo, que un JSON con `status: 404` realmente viaja con HTTP 404. El manejador extiende `ResponseEntityExceptionHandler` para conservar los errores estándar de Spring, incluido 405.

No se atribuye a Builder la persistencia ni el control de transacciones. Tampoco se considera que el alcance singleton de un bean Spring, por sí solo, reemplace el patrón explícitamente desarrollado.

## Modelo y API

| Atributo | Java | Columna Oracle |
|---|---|---|
| `id` | Long | `ID NUMBER(19,0)`; secuencia `LIBRO_SEQ` |
| `titulo` | String | `TITULO VARCHAR2(200 CHAR)` |
| `autor` | String | `AUTOR VARCHAR2(120 CHAR)` |
| `anioPublicacion` | Integer | `ANIO_PUBLICACION NUMBER(10,0)` |
| `genero` | String | `GENERO VARCHAR2(80 CHAR)` |

El ID se genera en el servidor. Título, autor y género son obligatorios y tienen longitud máxima; el año debe ser entero, positivo y no futuro. El ID de consulta debe ser positivo. Los textos se normalizan eliminando espacios externos.

| Método | Ruta | Resultado exitoso |
|---|---|---|
| GET | `/api/libros` | 200, catálogo |
| GET | `/api/libros/{id}` | 200, libro |
| POST | `/api/libros` | 201, libro y cabecera Location |
| PUT | `/api/libros/{id}` | 200, libro actualizado |
| DELETE | `/api/libros/{id}` | 204, sin contenido |
| GET | `/api/estado` | 200, nombre del proyecto generado |

Recursos inexistentes devuelven 404; datos inválidos, 400. Los errores inesperados se registran en el servidor y devuelven un mensaje genérico sin traza interna.

## Arquetipo y generación

1. Se preparó y probó `base-biblioteca` con paquete `cl.duoc.biblioteca.base`.
2. Se ejecutó `org.apache.maven.plugins:maven-archetype-plugin:3.4.1:create-from-project` manteniendo el parent Spring Boot.
3. Se conservó esa salida y se normalizó en `biblioteca-archetype` mediante el script incluido. Sus coordenadas son `cl.duoc.biblioteca:biblioteca-archetype:1.0.0`.
4. Se ejecutó `clean install`. Su prueba interna generó `biblioteca-prueba`, con paquete `cl.duoc.validacion.prueba`, y ejecutó `verify`.
5. Se ejecutó `archetype:generate` para crear `ms-biblioteca`, grupo y paquete `cl.duoc.biblioteca.generada`, versión `1.0.0`.
6. Se compiló el proyecto generado, se ejecutó y se comprobó su API con la colección de Postman mediante Newman.

`archetype-metadata.xml` declara conjuntos de archivos Java con `packaged="true"` y `filtered="true"`, por lo que Maven coloca los archivos bajo el nuevo paquete y sustituye las referencias. La plantilla parametriza `groupId`, `artifactId`, `version` y `package`, incluido `spring.application.name`. SQL, recursos de pruebas, Wrapper y `.gitignore` se conservan. Las expresiones Spring como `${DB_URL}` se escapan durante la fase Velocity para que lleguen intactas al proyecto generado.

El arquetipo es específico del dominio Biblioteca: reutiliza CRUD, entidad, validaciones, Builder y pruebas. No pretende ser una plantilla genérica vacía para cualquier dominio.

## Verificación y evidencia

Los resultados observados y totales definitivos están en `../evidencias/RESUMEN.md`. Se incluyen logs de creación, instalación, generación y compilación, más el reporte JSON Newman de las respuestas HTTP reales.

Las pruebas del Builder comprueban construcción completa, rechazo de estado exitoso, campos ausentes, copia defensiva y objetos independientes. Los tests de API comprueban CRUD, campos inválidos, año futuro/decimal, ID inválido y ausente, y correspondencia entre cuerpo de error y estado HTTP.

Entorno de comprobación: Java 21.0.13 y Maven 3.9.11. El runtime disponible carece de `ct.sym`; por ello las ejecuciones Maven locales desactivan `maven.compiler.release` y usan `source=21` / `target=21`. El POM entregado conserva `java.version=21` y se ejecuta con los comandos normales sobre un JDK 21 completo. Esta adaptación está visible en los logs; no altera el código generado ni sustituye tests por resultados simulados.

La colección Postman se ejecutó automáticamente mediante Newman sobre el proceso Spring Boot real con perfil `demo`. Esto verifica HTTP y H2; no constituye evidencia de conexión a Oracle ni de interacción con la interfaz gráfica de Postman. La conexión Oracle y sus capturas siguen pendientes del entorno del estudiante.

## Correspondencia con la pauta

| Criterio | Evidencia incluida | Límite |
|---|---|---|
| Git como repositorio | Historial, ramas y bundle recuperable | Falta publicar URL directa |
| Patrón en Spring Boot | `ApiError.Builder` usado por el manejador y sus tests | Sin limitación funcional observada en demo |
| Patrón dentro del arquetipo | Plantillas de DTO, manejador y tests | Incluido en la generación real |
| Arquetipo propio aplicado | Logs create/install/generate y proyecto con paquete distinto | No se acredita proyecto original de semana 1 |
| CRUD Oracle y Postman | Driver, perfil, SQL, colección y procedimiento | Ejecución Oracle pendiente; evidencia actual H2 |

## Referencias

- Instrucciones específicas, pauta y guía DSY2205, Experiencia 2, semana 4, proporcionadas en el curso.
- Anuncio del docente y materiales `S4A.zip` / `guía_arquetipo.docx`, como referencia del procedimiento. No se afirma haber revisado la grabación.
- Apache Maven: https://maven.apache.org/archetype/maven-archetype-plugin/create-from-project-mojo.html
- Apache Maven: https://maven.apache.org/archetype/maven-archetype-plugin/generate-mojo.html
