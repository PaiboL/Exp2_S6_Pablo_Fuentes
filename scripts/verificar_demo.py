"""Prueba integrada local H2. Requiere JAR y Angular compilados, qa instalada y Chromium."""
import os,sys,time,subprocess,threading,json
from pathlib import Path
from http.server import ThreadingHTTPServer,SimpleHTTPRequestHandler
import requests
ROOT=Path(__file__).resolve().parents[1]
os.chdir(ROOT)
session=requests.Session();session.trust_env=False
class Server(SimpleHTTPRequestHandler):
 def __init__(self,*a,**k):super().__init__(*a,directory=str(ROOT/'frontend/dist/biblioteca/browser'),**k)
 def log_message(self,*a):pass
 def route(self):
  if self.path.startswith('/api/'):
   body=self.rfile.read(int(self.headers.get('Content-Length',0)))
   headers={k:v for k,v in self.headers.items() if k.lower() not in ['host','connection','content-length','accept-encoding']}
   try:r=session.request(self.command,'http://127.0.0.1:8080'+self.path,data=body,headers=headers,timeout=15)
   except requests.RequestException:self.send_error(502,'Backend no disponible');return
   self.send_response(r.status_code)
   for name in ['Content-Type','Location']:
    if name in r.headers:self.send_header(name,r.headers[name])
   self.end_headers()
   try:self.wfile.write(r.content)
   except BrokenPipeError:pass
   return
  if self.command!='GET':self.send_error(405);return
  if not (ROOT/'frontend/dist/biblioteca/browser'/self.path.lstrip('/').split('?')[0]).is_file():self.path='/index.html'
  super().do_GET()
 do_GET=do_POST=do_PUT=do_DELETE=do_PATCH=do_OPTIONS=route
def main():
 evidence=ROOT/'evidencias';evidence.mkdir(exist_ok=True)
 server=ThreadingHTTPServer(('127.0.0.1',4200),Server)
 thread=threading.Thread(target=server.serve_forever,daemon=True);thread.start()
 log=open(evidence/'runtime_demo_s6.log','w')
 process=subprocess.Popen(['java','-Xmx256m','-jar',str(ROOT/'ms-biblioteca/target/ms-biblioteca-1.0.0.jar'),'--spring.profiles.active=demo'],stdout=log,stderr=subprocess.STDOUT)
 try:
  for _ in range(120):
   if process.poll() is not None:raise RuntimeError('Spring Boot terminó; revisa runtime_demo_s6.log')
   try:
    if session.get('http://127.0.0.1:8080/actuator/health/readiness',timeout=1).status_code==200:break
   except requests.RequestException:pass
   time.sleep(1)
  else:raise RuntimeError('Spring Boot no quedó disponible')
  print('Spring Boot iniciado con H2; readiness incluye conexión a base de datos.',flush=True)
  newman=os.environ.get('NEWMAN_JS',str(ROOT/'qa/node_modules/newman/bin/newman.js'))
  env={**os.environ,'HTTP_PROXY':'','HTTPS_PROXY':'','ALL_PROXY':'','NO_PROXY':'127.0.0.1,localhost'}
  with open(evidence/'04_postman.log','w') as out:
   subprocess.run(['node',newman,'run','postman/Biblioteca_S6.postman_collection.json','-e','postman/Prueba_automatizada.postman_environment.json','--reporters','cli,json','--reporter-json-export','evidencias/04_postman.json','--timeout-request','15000'],env=env,stdout=out,stderr=subprocess.STDOUT,check=True)
  print('Postman aprobado a través del proxy de integración.',flush=True)
  subprocess.run(['node','qa/browser.cjs'],env={**env,'QA_ENTORNO':'Spring Boot S4 + Angular S3; H2/demo, proxy HTTP Python de prueba; sin Docker ni Oracle'},check=True)
 finally:
  process.terminate()
  try:process.wait(timeout=15)
  except subprocess.TimeoutExpired:process.kill();process.wait()
  log.close();server.shutdown();server.server_close()
if __name__=='__main__':main()
