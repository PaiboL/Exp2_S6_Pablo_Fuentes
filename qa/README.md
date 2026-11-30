# Reproducir las pruebas de integración

Desde la raíz, compilar el backend con JDK 21 y el frontend con Node.js. Instalar las dependencias QA:

```powershell
cd ms-biblioteca
.\mvnw.cmd clean verify
cd ../frontend
npm ci
npm run build
npm test
cd ..
npm ci --prefix qa
cd qa
npx playwright install chromium
cd ..
python -m pip install -r qa/requirements.txt
python scripts/verificar_demo.py
```

El verificador inicia el JAR con H2 y un servidor HTTP de prueba que sirve Angular y reenvía la API. No ejecuta Docker ni Nginx. Usa puertos 8080 y 4200, que deben estar libres. Termina el proceso Java al finalizar y genera evidencia identificada como demo.

Para probar la interfaz ya ejecutada en Docker/Oracle, establecer BASE_URL=http://127.0.0.1:8080 y QA_ENTORNO con una descripción real del entorno, y ejecutar `node qa/browser.cjs` desde la raíz. Crea y elimina únicamente su propio libro. No ejecutarlo sobre producción. Esta prueba no sustituye la comprobación SQL y de persistencia del script Oracle.

CHROME_BIN permite elegir el ejecutable Chromium. QA_SINGLE_PROCESS es una adaptación opcional para entornos de pruebas restringidos; no es necesaria normalmente en Windows. El entorno de preparación utilizó Chromium headless con esa opción y compilación Java source/target 21.
