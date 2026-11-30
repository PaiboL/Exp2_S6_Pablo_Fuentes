const { chromium } = require('playwright');
const fs = require('fs');
const base = process.env.BASE_URL || 'http://127.0.0.1:4200';
(async () => {
  const browser = await chromium.launch({headless:true,
    ...(process.env.CHROME_BIN ? {executablePath:process.env.CHROME_BIN}:{}),
    args: process.env.QA_SINGLE_PROCESS ? ['--no-sandbox','--single-process','--no-zygote','--in-process-gpu','--disable-dev-shm-usage'] : ['--disable-dev-shm-usage']});
  const page = await browser.newPage();
  const checks=[], errors=[], http=[];
  page.on('pageerror', e=>errors.push(e.message));
  page.on('response', r=>{if(r.url().includes('/api/')) http.push({method:r.request().method(),path:new URL(r.url()).pathname,status:r.status()});});
  const ok = msg=>{checks.push(msg);console.log('OK '+msg);};
  let id;
  try {
    await page.goto(base);
    await page.getByRole('heading',{name:'Colección de libros'}).waitFor();
    await page.getByRole('button',{name:'Actualizar',exact:true}).waitFor();
    await page.waitForFunction(()=>!document.querySelector('.loading'));
    ok('GET catálogo desde Angular y API real');
    for(const width of [375,768,1280]) {
      await page.setViewportSize({width,height:900});
      if(await page.evaluate(()=>document.documentElement.scrollWidth>innerWidth+1))throw Error('Desborde a '+width);
      ok('Interfaz sin desborde horizontal a '+width+' px');
    }
    await page.getByRole('button',{name:'Registrar libro',exact:true}).click();
    await page.getByText('Escribe un título de 1 a 200 caracteres.').waitFor();
    if(http.some(x=>x.method==='POST'))throw Error('El formulario inválido envió POST');
    ok('Formulario inválido bloquea el envío');
    await page.locator('#titulo').fill('Integración S6 navegador');
    await page.locator('#autor').fill('Autor de prueba');
    await page.locator('#anio').fill('2020');
    await page.locator('#genero').fill('Ensayo');
    const created=page.waitForResponse(r=>r.request().method()==='POST'&&r.url().endsWith('/api/libros'));
    await page.getByRole('button',{name:'Registrar libro',exact:true}).click();
    const response=await created;if(response.status()!==201)throw Error('POST no devuelve 201');
    const book=await response.json();id=book.id;
    await page.getByRole('status').filter({hasText:'Libro registrado correctamente.'}).waitFor();
    await page.reload();await page.getByRole('cell',{name:book.titulo,exact:true}).waitFor();
    ok('POST 201 y registro recuperado del backend después de recargar');
    await page.locator('#buscar').fill(String(id));await page.getByRole('button',{name:'Buscar',exact:true}).click();
    await page.getByRole('heading',{name:'Detalle del libro '+id,exact:true}).waitFor();
    ok('GET por ID presenta los atributos en el detalle');
    await page.getByRole('button',{name:'Editar '+book.titulo,exact:true}).click();
    await page.getByRole('heading',{name:'Editar libro '+id,exact:true}).waitFor();
    await page.locator('#titulo').fill('Integración S6 actualizada');
    const updated=page.waitForResponse(r=>r.request().method()==='PUT');
    await page.getByRole('button',{name:'Guardar cambios',exact:true}).click();
    if((await updated).status()!==200)throw Error('PUT no devuelve 200');
    await page.reload();await page.getByRole('cell',{name:'Integración S6 actualizada',exact:true}).waitFor();
    ok('PUT 200 y cambio recuperado después de recargar');
    await page.getByRole('button',{name:'Eliminar Integración S6 actualizada',exact:true}).click();
    await page.getByRole('button',{name:'Cancelar',exact:true}).click();
    if((await page.request.get(base+'/api/libros/'+id)).status()!==200)throw Error('Cancelar eliminó datos');
    ok('Cancelar eliminación conserva el registro');
    await page.getByRole('button',{name:'Eliminar Integración S6 actualizada',exact:true}).click();
    const deleted=page.waitForResponse(r=>r.request().method()==='DELETE');
    await page.getByRole('button',{name:'Confirmar eliminación'}).click();
    if((await deleted).status()!==204)throw Error('DELETE no devuelve 204');
    await page.getByRole('cell',{name:'Integración S6 actualizada',exact:true}).waitFor({state:'hidden'});
    if((await page.request.get(base+'/api/libros/'+id)).status()!==404)throw Error('El registro sigue en API');
    ok('DELETE 204 elimina en interfaz y API; consulta posterior 404');
    await page.locator('#buscar').fill(String(id));await page.getByRole('button',{name:'Buscar',exact:true}).click();
    await page.getByRole('alert').filter({hasText:'No existe un libro con ese ID.'}).waitFor();
    ok('La interfaz informa el 404 del backend');
    await page.route('**/api/libros',route=>route.abort());
    await page.getByRole('button',{name:'Actualizar',exact:true}).click();
    await page.getByRole('alert').filter({hasText:'No se pudo conectar con la biblioteca.'}).waitFor();
    await page.unroute('**/api/libros');
    await page.getByRole('button',{name:'Actualizar',exact:true}).click();
    await page.waitForFunction(()=>!document.querySelector('.loading')&&!document.querySelector('[role="alert"]'));
    ok('Error de conexión y recuperación al reintentar');
    if(errors.length)throw Error(errors.join('\n'));
    ok('Sin errores JavaScript no controlados');
    fs.mkdirSync('evidencias',{recursive:true});
    fs.writeFileSync('evidencias/05_navegador.json',JSON.stringify({entorno:process.env.QA_ENTORNO||'HTTP real; comprobar perfil de base de datos',checks,http,errors},null,2));
  } finally {
    if(id)await page.request.delete(base+'/api/libros/'+id).catch(()=>{});
    await browser.close();
  }
})().catch(e=>{console.error(e);process.exit(1);});
