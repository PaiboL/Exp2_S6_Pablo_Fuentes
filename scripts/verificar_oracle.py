"""Verificación real de Oracle local en Docker. Modifica y limpia solo un libro de prueba."""
from pathlib import Path
from datetime import datetime,timezone
import subprocess,json,uuid,time,os
import requests
ROOT=Path(__file__).resolve().parents[1]
os.chdir(ROOT)
out=ROOT/'evidencias/oracle';out.mkdir(parents=True,exist_ok=True)
session=requests.Session();session.trust_env=False
base='http://127.0.0.1:8080';checks=[];book_id=None
def docker(*args,input=None):
 result=subprocess.run(['docker','compose',*args],input=input,text=True,capture_output=True)
 if result.returncode:raise RuntimeError(result.stderr or result.stdout)
 return result.stdout
def req(method,path,data=None,status=200):
 response=session.request(method,base+path,json=data,timeout=30)
 assert response.status_code==status,(method,path,response.status_code,response.text[:300])
 return response.json() if response.content else None
def oracle_count(identifier):
 sql=f'WHENEVER SQLERROR EXIT SQL.SQLCODE\nSET HEADING OFF FEEDBACK OFF PAGESIZE 0\nSELECT COUNT(*) FROM libros WHERE id = {int(identifier)};\nEXIT\n'
 text=docker('exec','-T','oracle','bash','-lc','sqlplus -s "$APP_USER/$APP_USER_PASSWORD@//localhost:1521/FREEPDB1"',input=sql)
 (out/'consulta_sql.txt').write_text(text)
 return int(text.strip())
success=False
try:
 docker('up','--build','-d','--wait','--wait-timeout','600')
 (out/'contenedores.txt').write_text(docker('ps'))
 data={'titulo':'Verificación Oracle '+uuid.uuid4().hex[:8],'autor':'Prueba de integración','anioPublicacion':2020,'genero':'Ensayo'}
 book=req('POST','/api/libros',data,201);book_id=book['id'];checks.append('POST devuelve 201')
 assert oracle_count(book_id)==1;checks.append('Registro consultado directamente en Oracle mediante SQL*Plus')
 assert req('GET',f'/api/libros/{book_id}')['titulo']==data['titulo'];checks.append('GET por ID')
 assert any(x['id']==book_id for x in req('GET','/api/libros'));checks.append('GET listado')
 data['titulo']+=' actualizado';assert req('PUT',f'/api/libros/{book_id}',data)['titulo']==data['titulo'];checks.append('PUT devuelve el cambio')
 docker('restart','oracle')
 docker('up','-d','--wait','--wait-timeout','600')
 for attempt in range(60):
  try:
   assert req('GET',f'/api/libros/{book_id}')['titulo']==data['titulo'];break
  except (requests.RequestException,AssertionError):
   if attempt==59:raise
   time.sleep(2)
 assert oracle_count(book_id)==1;checks.append('Persistencia tras reiniciar el contenedor Oracle')
 req('DELETE',f'/api/libros/{book_id}',status=204)
 req('GET',f'/api/libros/{book_id}',status=404)
 assert oracle_count(book_id)==0;checks.append('DELETE y ausencia confirmada por SQL')
 book_id=None
 newman=ROOT/'qa/node_modules/newman/bin/newman.js'
 with (out/'postman.log').open('w') as log:
  subprocess.run(['node',str(newman),'run','postman/Biblioteca_S6.postman_collection.json','-e','postman/Integracion_local.postman_environment.json','--reporters','cli,json','--reporter-json-export',str(out/'postman.json'),'--timeout-request','30000'],stdout=log,stderr=subprocess.STDOUT,check=True)
 checks.append('Colección Postman/Newman contra Oracle a través de Nginx')
 success=True
finally:
 if book_id is not None:
  try:req('DELETE',f'/api/libros/{book_id}',status=204)
  except Exception:print('Revisar limpieza del libro de prueba',book_id)
 (out/'resultado.json').write_text(json.dumps({'fecha':datetime.now(timezone.utc).isoformat(),'entorno':'Docker Compose y Oracle local','aprobado':success,'checks':checks},ensure_ascii=False,indent=2))
print('Verificación Oracle completada. Evidencias en evidencias/oracle. Comprueba además el CRUD visual en el navegador.')
