# Matriz de pruebas S7

| Grupo | Escenarios comprobados | Técnica |
|---|---|---|
| Servicio HTTP y pruebas heredadas | GET colección/ID, POST/PUT cuerpo y URL, DELETE 204, errores y creación en fachada | HttpTestingController, respuestas controladas y verificación sin solicitudes pendientes |
| BibliotecaFacade | Catálogo, selección, callbacks, creación/edición/eliminación, conservación de otros registros, errores y reintento | SpyObj del servicio; Subject para observar carga antes y después de la respuesta |
| AppComponent | Inicio, búsquedas válidas/ inválidas, campos requeridos, espacios, máximos, año entero, recorte de textos, edición y confirmación | TestBed, formularios reactivos y eventos reales del DOM |
| LibroListaComponent | Cinco atributos, estado vacío, eventos ver/editar/eliminar, bloqueo y actualización de filas | Inputs y outputs del componente standalone |

Cada caso recibe un TestBed y dobles nuevos mediante beforeEach. Las respuestas HTTP no usan una base compartida. Jasmine ejecuta en orden aleatorio con semilla reproducible 714; puede cambiarse con JASMINE_SEED.

Los tests comprueban resultados, datos enviados y acciones que no deben ocurrir. Por ejemplo: un formulario inválido no guarda; una eliminación fallida no borra el catálogo; la edición utiliza la respuesta confirmada del servidor; cancelar el diálogo no elimina.

## Correspondencia con la pauta

| Criterio | Evidencia |
|---|---|
| Git | Rama de entrega y bundle con historial local |
| Angular para SonarQube | frontend/sonar-project.properties, dependencia @sonar/scan y scripts npm |
| Karma | karma.conf.cjs con Jasmine, ChromeHeadless, reportes y umbrales 80 % |
| Pruebas integradas | Cuatro archivos spec, log Karma y XML Generic Test Executions importable |
| Cobertura en SonarQube | LCOV, HTML y resultados del análisis en evidencias/sonarqube |

No se eliminan funciones del análisis para elevar artificialmente el porcentaje. `sonar.exclusions` separa exclusivamente los archivos de pruebas; el código de aplicación permanece dentro de `sonar.sources=src`.
