# Ejecución local de SonarQube

## Preparar el servidor

Si ya tienes un SonarQube local operativo, utiliza ese servidor. No necesitas instalar otro para analizar este frontend.

La evidencia de esta entrega se obtiene con SonarQube Community Build 24.12.0.100206, instalado desde su ZIP oficial, y SonarScanner para npm 5.1.0. Es una instalación académica local. No se incluye la distribución del servidor dentro del ZIP de la actividad.

Distribución utilizada: https://binaries.sonarsource.com/Distribution/sonarqube/sonarqube-24.12.0.100206.zip

1. Extraer SonarQube fuera de la carpeta del proyecto.
2. Usar un JDK compatible con esa versión. La guía del curso utiliza JDK 17 para el servidor. Para ejecutar esta versión con Java 21, agregar en `conf/sonar.properties` las opciones utilizadas en la preparación:

```properties
sonar.web.host=127.0.0.1
sonar.web.port=9000
sonar.web.javaAdditionalOpts=-Djava.security.manager=allow
sonar.ce.javaAdditionalOpts=-Djava.security.manager=allow
```

3. En Windows, iniciar `bin/windows-x86-64/StartSonar.bat` y esperar el mensaje de servidor disponible.
4. Abrir http://localhost:9000. En una instalación nueva, iniciar con admin/admin y cambiar la clave cuando lo solicite.
5. Crear un proyecto local con nombre `Biblioteca Pablo Fuentes - S7` y clave exacta `biblioteca-pablo-fuentes-s7`.
6. En la sección de seguridad de la cuenta, generar un token con permiso de análisis. Mantenerlo únicamente en la variable `SONAR_TOKEN` del equipo.

La versión reciente 26.11 no pudo iniciar en el entorno de preparación por falta de `/proc/self/coredump_filter`. Se utilizó la versión anterior indicada para ejecutar un análisis real. La configuración de pruebas y los formatos LCOV y Generic Test Execution son independientes del binario del servidor.

## Ejecutar y consultar

Desde `frontend`:

```powershell
npm ci
$env:SONAR_HOST_URL = 'http://localhost:9000'
$env:SONAR_TOKEN = Read-Host 'Token de SonarQube'
npm run verify:sonar
Remove-Item Env:SONAR_TOKEN
```

El comando incluye las pruebas y el análisis; no utiliza reportes vacíos o simulados. Para ejecutar las etapas separadas:

```powershell
npm run test:coverage
npm run sonar
```

SonarQube no ejecuta Jasmine: importa el LCOV que genera Karma/Istanbul y el XML de resultados. SonarScanner envía el código y los informes al servidor local.

## Qué revisar

- Proyecto: `biblioteca-pablo-fuentes-s7`.
- Sección Overall Code / Código general: cobertura global, no solo New Code.
- Pestaña Measures / Medidas: Coverage, Lines to cover, Uncovered lines y Unit tests.
- Registro del scanner: importación LCOV y Generic Test Executions.
- `evidencias/sonarqube/resultado.json`: análisis procesado, métricas y Quality Gate.

El verificador espera el análisis recién creado mediante su `ceTaskId`; no usa por defecto los resultados de una ejecución anterior. Consulta la cobertura global y exige al menos 80 %.

## Diagnóstico

| Problema | Revisión |
|---|---|
| Chrome no encontrado | Definir CHROME_BIN con la ruta del Chrome instalado. |
| Conexión rechazada en 9000 | Esperar a que SonarQube termine de iniciar y revisar sus logs web/es. |
| HTTP 401/403 | Revisar token, permisos del proyecto y SONAR_HOST_URL. |
| Cobertura 0 o LCOV no encontrado | Ejecutar desde frontend y generar primero coverage/biblioteca/lcov.info. |
| Rutas LCOV no resueltas | Mantener src relativo al directorio frontend. No ejecutar sonar desde la raíz del repositorio. |
| Error de Java del scanner | Usar el aprovisionamiento del scanner o Java 21 compatible. Con Java local, se puede pasar -Dsonar.scanner.skipJreProvisioning=true. |
| Quality Gate distinto de la cobertura | Revisar el detalle completo: puede evaluar duplicación, seguridad y código nuevo. No cambiar el gate para ocultar hallazgos. |

## Referencia técnica

SonarSource, cobertura JavaScript/TypeScript: https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/test-coverage/javascript-typescript-test-coverage

La propiedad vigente usada es `sonar.javascript.lcov.reportPaths`, también para TypeScript. El proyecto conserva el token fuera de `sonar-project.properties`.
