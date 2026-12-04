# Biblioteca integrada de Semana 6

Pablo Fuentes · DSY2205 · Experiencia 3 Semana 6

Integra el frontend Angular de Semana 3 con el microservicio `ms-biblioteca` generado mediante el arquetipo propio de Semana 4. Mantiene ID, título, autor, año de publicación y género, junto con las cinco operaciones REST.

Git directo: https://github.com/PaiboL/Exp2_S6_Pablo_Fuentes/tree/entrega-dsy2205-s6

El repositorio remoto conserva otras actividades en main. Abrir la rama completa del enlace anterior. El ZIP de esta actividad se llama `Exp3_S6_Pablo_Fuentes.zip`.

## Ejecutar en Windows con Docker Desktop

1. Extraer el ZIP. Iniciar Docker Desktop con contenedores Linux.
2. Abrir PowerShell en la carpeta que contiene `compose.yaml`.
3. Generar claves locales: `powershell -ExecutionPolicy Bypass -File scripts/configurar.ps1`. Alternativa: `python scripts/configurar.py`.
4. Validar: `docker compose config --quiet`.
5. Ejecutar: `docker compose up --build -d --wait --wait-timeout 600`.
6. Abrir http://localhost:8080. Consultar `docker compose ps` si aún no responde.
7. Importar `postman/Biblioteca_S6.postman_collection.json` y `postman/Integracion_local.postman_environment.json` en Postman. Ejecutar en orden.

La primera descarga de Oracle puede tardar varios minutos. La aplicación permite registrar, consultar, editar y eliminar. El ID lo asigna el backend. Para detener conservando datos: `docker compose down`. No agregar `-v`: eliminaría el volumen de la base de datos.

## Qué se comprobó

- Compilación del backend y 18 pruebas Java aprobadas con H2.
- Compilación Angular y 8 pruebas Jasmine aprobadas.
- 16 solicitudes y 34 aserciones Postman/Newman aprobadas mediante HTTP.
- 13 comprobaciones de navegador: CRUD real, recarga, errores, cancelación y adaptación a 375, 768 y 1280 px.
- Instalación del arquetipo y generación/compilación de su proyecto de prueba.

El entorno de preparación no dispone de motor Docker. Por eso no se declara ejecución de contenedores ni conexión real Oracle: esas comprobaciones permanecen pendientes. H2 no reemplaza la evidencia Oracle. Los archivos en `evidencias/semana4` son antecedentes; los logs numerados de la raíz de `evidencias` corresponden a esta actividad.

## Completar la comprobación Oracle

Con Python, Node.js y Docker Desktop disponibles:

```powershell
python -m pip install -r qa/requirements.txt
npm ci --prefix qa
python scripts/verificar_oracle.py
```

El script construye e inicia la solución, comprueba CRUD mediante HTTP y SQL directo, reinicia Oracle para verificar persistencia y ejecuta Postman/Newman. Solo elimina el libro que crea para la prueba; la colección hace lo mismo con su propio registro. Guarda resultados reales en `evidencias/oracle` y falla si no se cumple una comprobación. El script todavía no fue ejecutado contra Oracle durante la preparación.

Después, repetir el CRUD desde la interfaz y conservar evidencia de Network, Docker y SQL. Ver pasos en `documentacion/01_Ejecucion_y_evidencia.md`.

## Organización

| Carpeta | Contenido |
|---|---|
| frontend | Angular de Semana 3 con patrón Facade, HttpClient y formularios reactivos |
| ms-biblioteca | Microservicio generado en Semana 4, Builder y disponibilidad de la base |
| base-biblioteca y biblioteca-archetype | Base y arquetipo original reproducible |
| distribucion | Arquetipo Maven empaquetado para el ZIP |
| database y docker | SQL Oracle e inicialización del contenedor |
| postman y qa | Pruebas del contrato y de integración visual |
| documentacion | Informe, instrucciones y texto para el AVA |
| antecedentes | Documentación histórica y huellas de los archivos originales |

`compose.yaml` utiliza Oracle local persistente. `compose.oracle.yaml` permite usar un Oracle existente, incluso Cloud, configurando las variables localmente. `compose.demo.yaml` usa H2 en memoria exclusivamente para práctica. No mezclar los tres archivos como overrides.

## Alcance de las instrucciones

La introducción general menciona la sumativa 2, pero las instrucciones específicas exigen la biblioteca de Semanas 3 y 4. Se sigue ese caso específico. El estudiante confirmó el 30 de noviembre de 2026 que el docente admite Docker Desktop local también en Semana 6. No se afirma un despliegue cloud. Esta formativa no solicita video Kaltura.

## Git y continuidad

El historial local proviene del commit S4 `f7bdeb694e5a485ac0bcf3309a083d001d92330b`; el frontend proviene de S3 `d47338234550bf9a4874a9ad56a86afc5899c78c`. Se trabaja en `feature/integracion-s6` y se conserva el historial en `historial-desarrollo.bundle`, incluido en el ZIP. Los commits remotos son de publicación y pueden tener identificadores distintos.

```powershell
git clone --branch entrega-dsy2205-s6 https://github.com/PaiboL/Exp2_S6_Pablo_Fuentes.git biblioteca-s6
# Para consultar el historial de construcción incluido en el ZIP:
git clone historial-desarrollo.bundle historial-local
```

Las credenciales y los wallets no se incluyen. La API del ejercicio no tiene autenticación; los puertos Docker se enlazan a 127.0.0.1 para la práctica local.
