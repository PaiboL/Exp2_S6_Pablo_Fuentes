import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { LibrosApiService } from './libros-api.service';
import { BibliotecaFacade } from './biblioteca.facade';

describe('Contrato REST de la biblioteca',()=>{
 let api:LibrosApiService;let http:HttpTestingController;
 const input={titulo:'Libro de prueba',autor:'Autor',anioPublicacion:2020,genero:'Ensayo'};
 const libro={id:100,...input};
 beforeEach(()=>{TestBed.configureTestingModule({providers:[provideHttpClient(),provideHttpClientTesting()]});api=TestBed.inject(LibrosApiService);http=TestBed.inject(HttpTestingController);});
 afterEach(()=>http.verify());
 it('GET lista los libros',()=>{api.listar().subscribe(x=>expect(x).toEqual([libro]));const r=http.expectOne('/api/libros');expect(r.request.method).toBe('GET');r.flush([libro]);});
 it('GET consulta por ID',()=>{api.obtener(100).subscribe(x=>expect(x.id).toBe(100));const r=http.expectOne('/api/libros/100');expect(r.request.method).toBe('GET');r.flush(libro);});
 it('POST envía los cuatro campos sin ID',()=>{api.crear(input).subscribe(x=>expect(x).toEqual(libro));const r=http.expectOne('/api/libros');expect(r.request.method).toBe('POST');expect(r.request.body).toEqual(input);r.flush(libro,{status:201,statusText:'Created'});});
 it('PUT mantiene el ID en la URL',()=>{api.actualizar(100,input).subscribe();const r=http.expectOne('/api/libros/100');expect(r.request.method).toBe('PUT');expect(r.request.body).toEqual(input);r.flush(libro);});
 it('DELETE acepta una respuesta sin contenido',()=>{api.eliminar(100).subscribe(x=>expect(x).toBeNull());const r=http.expectOne('/api/libros/100');expect(r.request.method).toBe('DELETE');r.flush(null,{status:204,statusText:'No Content'});});
 it('Facade informa 404 y finaliza la carga',()=>{const vm=TestBed.inject(BibliotecaFacade);vm.buscar(999);expect(vm.ocupado()).toBeTrue();http.expectOne('/api/libros/999').flush({},{status:404,statusText:'Not Found'});expect(vm.error()).toContain('No existe');expect(vm.ocupado()).toBeFalse();expect(vm.seleccionado()).toBeNull();});
 it('Facade conserva los datos cuando falla la eliminación',()=>{const vm=TestBed.inject(BibliotecaFacade);vm.libros.set([libro]);vm.eliminar(100);http.expectOne('/api/libros/100').flush({},{status:500,statusText:'Server Error'});expect(vm.libros()).toEqual([libro]);expect(vm.ocupado()).toBeFalse();});
 it('Facade agrega la respuesta confirmada por el backend',()=>{const vm=TestBed.inject(BibliotecaFacade);const done=jasmine.createSpy();vm.guardar(null,input,done);http.expectOne('/api/libros').flush(libro,{status:201,statusText:'Created'});expect(vm.libros()).toEqual([libro]);expect(done).toHaveBeenCalled();expect(vm.mensaje()).toContain('registrado');});
});
