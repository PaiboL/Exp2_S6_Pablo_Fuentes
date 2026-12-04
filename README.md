# Biblioteca — pruebas unitarias S7

Pablo Fuentes, DSY2205, Experiencia 3 Semana 7.

Continuación de la biblioteca S6. Se conserva el código funcional de Angular, el microservicio, el arquetipo Maven y Oracle. Esta entrega agrega pruebas y configuración de cobertura; no reconstruye la aplicación.

Git directo: https://github.com/PaiboL/Exp2_S6_Pablo_Fuentes/tree/entrega-dsy2205-s7

## Ejecutar las pruebas

Requisitos: Node.js 22.12 o superior compatible con Angular 20.3 (22 LTS recomendado), npm y Google Chrome instalado.

```powershell
cd frontend
npm ci
npm run test:coverage
npm run build
```

Si Chrome no se detecta, define `CHROME_BIN` con la ruta de su ejecutable. `npm run test:coverage` falla cuando cualquiera de las cuatro métricas globales de Karma baja del 80 %. Las pruebas usan HttpTestingController y dobles de los servicios: no requieren Oracle ni el microservicio encendido.

Resultados generados:

- `frontend/coverage/biblioteca/index.html`: informe HTML.
- `frontend/coverage/biblioteca/lcov.info`: cobertura para SonarQube.
- `frontend/coverage/biblioteca/coverage-summary.json`: métricas Karma.
- `frontend/reports/sonar-test-execution.xml`: resultados de las pruebas para SonarQube.

## Analizar en SonarQube local

1. Iniciar SonarQube en http://localhost:9000.
2. Crear un proyecto local con clave `biblioteca-pablo-fuentes-s7`.
3. Generar un token con permiso para ejecutar el análisis de ese proyecto.
4. Desde `frontend`, ejecutar:

```powershell
$env:SONAR_HOST_URL = 'http://localhost:9000'
$env:SONAR_TOKEN = Read-Host 'Token de tu SonarQube local'
npm run verify:sonar
Remove-Item Env:SONAR_TOKEN
```

El verificador vuelve a ejecutar las pruebas, envía LCOV y resultados, espera el procesamiento de SonarQube y consulta sus métricas. Falla si la cobertura global es menor a 80 %, no se importaron pruebas o existen pruebas fallidas. También conserva el Quality Gate real, que puede incluir criterios adicionales a la cobertura de esta actividad.

Abrir http://localhost:9000/dashboard?id=biblioteca-pablo-fuentes-s7 y revisar Overall Code / Código general. Detalles de instalación y diagnóstico en `documentacion/01_Ejecucion_SonarQube.md`.

## Resultados obtenidos

72 pruebas aprobadas. SonarQube registra 98,5 % de cobertura global (97,8 % de líneas y 100 % de condiciones); Quality Gate OK. Se conservan cinco observaciones de mantenibilidad, con 0 bugs y 0 vulnerabilidades detectadas. Las capturas de la interfaz y las respuestas de la API están en evidencias/sonarqube.

El ZIP incluye el informe Word, las capturas y el arquetipo compilado. El repositorio conserva los fuentes, configuraciones y evidencias.

## Evidencias y alcance

Las evidencias S7 están en la raíz de `evidencias`, `evidencias/cobertura` y `evidencias/sonarqube`. Los antecedentes S6 y S4 están separados en `evidencias/semana6`, `evidencias/semana4` y `antecedentes`.

Se pasó de 8 a 72 pruebas. Se comprueban contratos HTTP, estados de carga, respuestas exitosas, errores 0/400/404/500, validaciones, callbacks de edición, confirmación de eliminación y eventos del listado. La aplicación conserva sus funcionalidades S6. `evidencias/03_continuidad.json` contiene las huellas y confirma que el código de producción del frontend no cambió.

Karma instrumenta componentes, servicios y environment importados por las pruebas. No se excluyen componentes o servicios de cobertura. SonarQube analiza todo `src`, separa únicamente `*.spec.ts` como pruebas e incluye el arranque `main.ts` en su cálculo global. Por eso su porcentaje puede diferir del de Karma. Cobertura alta no significa ausencia de defectos ni sustituye pruebas de integración con Oracle.

El anuncio del docente acepta Karma/Jasmine o Vitest. Se mantiene Karma/Jasmine de S6; no se migra Angular por esta actividad. No se exige video Kaltura.

## Archivos incluidos

- Frontend modificado, pruebas y configuraciones SonarQube/Karma.
- Microservicio, base y arquetipo Maven, JAR del arquetipo en el ZIP.
- SQL Oracle y configuración Docker de S6.
- Informe S7, resultados reales y pasos reproducibles.
- Historial Git local en `historial-desarrollo.bundle` (ZIP).

Para ejecutar la aplicación integrada, consultar `antecedentes/README_S6.md`. El trabajo S7 no vuelve a certificar Docker ni Oracle; sus antecedentes de S6 se conservan con su alcance original.

## Git

La rama remota `entrega-dsy2205-s7` continúa la publicación de S6 en el mismo repositorio. El nombre histórico del repositorio incluye S6; el enlace directo selecciona S7. Se trabaja localmente en `feature/pruebas-s7` y se integra en main. El ZIP incluye el historial de construcción; el commit remoto corresponde a la publicación.

```powershell
git clone --branch entrega-dsy2205-s7 https://github.com/PaiboL/Exp2_S6_Pablo_Fuentes.git biblioteca-s7
# Historial local incluido en el ZIP:
git clone historial-desarrollo.bundle historial-local
```
