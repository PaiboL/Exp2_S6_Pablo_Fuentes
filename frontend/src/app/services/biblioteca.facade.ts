import { Injectable, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, Observable } from 'rxjs';
import { LibrosApiService } from './libros-api.service';
import { Libro, LibroInput } from '../models/libro';
@Injectable({providedIn:'root'})
export class BibliotecaFacade {
 private readonly api = inject(LibrosApiService);
 readonly libros = signal<Libro[]>([]);
 readonly seleccionado = signal<Libro|null>(null);
 readonly ocupado = signal(false);
 readonly error = signal('');
 readonly mensaje = signal('');
 private ejecutar<T>(request:Observable<T>, success:(value:T)=>void):void {
  this.ocupado.set(true); this.error.set(''); this.mensaje.set('');
  request.pipe(finalize(()=>this.ocupado.set(false))).subscribe({next:success,error:(e:HttpErrorResponse)=>{
   this.error.set(e.status===0 ? 'No se pudo conectar con la biblioteca. Revisa la conexión e inténtalo nuevamente.' : e.status===404 ? 'No existe un libro con ese ID.' : e.status===400 ? 'Datos inválidos. Revisa los campos del formulario.' : 'No se pudo completar la operación. Inténtalo nuevamente.');
  }});
 }
 cargar():void {this.ejecutar(this.api.listar(),data=>this.libros.set(data));}
 buscar(id:number, done?:(libro:Libro)=>void):void {
  this.seleccionado.set(null);
  this.ejecutar(this.api.obtener(id),libro=>{this.seleccionado.set(libro);done?.(libro);});
 }
 guardar(id:number|null, input:LibroInput, done:()=>void):void {
  this.ejecutar(id===null?this.api.crear(input):this.api.actualizar(id,input),libro=>{
   this.libros.update(items=>id===null?[...items,libro]:items.map(x=>x.id===id?libro:x));
   if(this.seleccionado()?.id===id) this.seleccionado.set(libro);
   this.mensaje.set(id===null?'Libro registrado correctamente.':'Libro actualizado correctamente.');done();
  });
 }
 eliminar(id:number):void {
  this.ejecutar(this.api.eliminar(id),()=>{
   this.libros.update(items=>items.filter(x=>x.id!==id));
   if(this.seleccionado()?.id===id)this.seleccionado.set(null);
   this.mensaje.set('Libro eliminado correctamente.');
  });
 }
}
