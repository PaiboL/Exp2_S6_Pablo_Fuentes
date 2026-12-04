import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { Subject, of, throwError } from 'rxjs';
import { BibliotecaFacade } from './biblioteca.facade';
import { LibrosApiService } from './libros-api.service';
import { Libro } from '../models/libro';

describe('BibliotecaFacade: estado y respuestas', () => {
 let vm: BibliotecaFacade;
 let api: jasmine.SpyObj<LibrosApiService>;
 const input = {titulo: 'Biblioteca', autor: 'Pablo', anioPublicacion: 2020, genero: 'Ensayo'};
 const libro: Libro = {id: 10, ...input};
 const otro: Libro = {id: 20, ...input, titulo: 'Otro libro'};
 beforeEach(() => {
  api = jasmine.createSpyObj('LibrosApiService', ['listar', 'obtener', 'crear', 'actualizar', 'eliminar']);
  TestBed.configureTestingModule({providers: [{provide: LibrosApiService, useValue: api}]});
  vm = TestBed.inject(BibliotecaFacade);
 });
 it('inicia sin datos, mensajes ni solicitudes', () => {
  expect(vm.libros()).toEqual([]); expect(vm.seleccionado()).toBeNull();
  expect(vm.ocupado()).toBeFalse(); expect(vm.error()).toBe(''); expect(vm.mensaje()).toBe('');
 });
 it('activa carga hasta recibir el catálogo y limpia mensajes anteriores', () => {
  const respuesta = new Subject<Libro[]>(); api.listar.and.returnValue(respuesta);
  vm.error.set('Anterior'); vm.mensaje.set('Anterior'); vm.cargar();
  expect(vm.ocupado()).toBeTrue(); expect(vm.error()).toBe(''); expect(vm.mensaje()).toBe('');
  respuesta.next([libro]); respuesta.complete();
  expect(vm.libros()).toEqual([libro]); expect(vm.ocupado()).toBeFalse();
 });
 it('reemplaza el catálogo y acepta una lista vacía', () => {
  vm.libros.set([libro]); api.listar.and.returnValue(of([])); vm.cargar(); expect(vm.libros()).toEqual([]);
 });
 it('borra el detalle anterior mientras consulta y selecciona la respuesta', () => {
  const respuesta = new Subject<Libro>(); api.obtener.and.returnValue(respuesta); vm.seleccionado.set(otro);
  vm.buscar(10); expect(vm.seleccionado()).toBeNull(); expect(api.obtener).toHaveBeenCalledOnceWith(10);
  respuesta.next(libro); respuesta.complete(); expect(vm.seleccionado()).toEqual(libro); expect(vm.ocupado()).toBeFalse();
 });
 it('entrega el libro confirmado al callback de edición', () => {
  api.obtener.and.returnValue(of(libro)); const done = jasmine.createSpy(); vm.buscar(10, done);
  expect(done).toHaveBeenCalledOnceWith(libro);
 });
 it('crea con el ID devuelto por la API y conserva el catálogo existente', () => {
  api.crear.and.returnValue(of(libro)); vm.libros.set([otro]); const done = jasmine.createSpy();
  vm.guardar(null, input, done);
  expect(api.crear).toHaveBeenCalledOnceWith(input); expect(api.actualizar).not.toHaveBeenCalled();
  expect(vm.libros()).toEqual([otro, libro]); expect(vm.seleccionado()).toBeNull();
  expect(vm.mensaje()).toBe('Libro registrado correctamente.'); expect(done).toHaveBeenCalledTimes(1);
 });
 it('actualiza catálogo y detalle con la respuesta del servidor, conservando otros libros', () => {
  const actualizado = {...libro, titulo: 'Confirmado por servidor'};
  api.actualizar.and.returnValue(of(actualizado)); vm.libros.set([libro, otro]); vm.seleccionado.set(libro);
  const done = jasmine.createSpy(); vm.guardar(10, input, done);
  expect(api.actualizar).toHaveBeenCalledOnceWith(10, input); expect(api.crear).not.toHaveBeenCalled();
  expect(vm.libros()).toEqual([actualizado, otro]); expect(vm.seleccionado()).toEqual(actualizado);
  expect(vm.mensaje()).toBe('Libro actualizado correctamente.'); expect(done).toHaveBeenCalledTimes(1);
 });
 it('editar un libro no reemplaza el detalle de otro', () => {
  api.actualizar.and.returnValue(of(libro)); vm.seleccionado.set(otro); vm.libros.set([otro]);
  vm.guardar(10, input, () => {}); expect(vm.seleccionado()).toEqual(otro); expect(vm.libros()).toEqual([otro]);
 });
 it('elimina del catálogo y cierra el detalle correspondiente', () => {
  api.eliminar.and.returnValue(of(undefined)); vm.libros.set([libro, otro]); vm.seleccionado.set(libro);
  vm.eliminar(10); expect(api.eliminar).toHaveBeenCalledOnceWith(10);
  expect(vm.libros()).toEqual([otro]); expect(vm.seleccionado()).toBeNull(); expect(vm.mensaje()).toContain('eliminado');
 });
 it('conserva el detalle de otro libro al eliminar', () => {
  api.eliminar.and.returnValue(of(undefined)); vm.libros.set([libro, otro]); vm.seleccionado.set(otro);
  vm.eliminar(10); expect(vm.seleccionado()).toEqual(otro);
 });
 it('permite eliminar cuando no hay detalle seleccionado', () => {
  api.eliminar.and.returnValue(of(undefined)); vm.eliminar(10); expect(vm.seleccionado()).toBeNull();
 });
 for (const [status, mensaje] of [[0, 'No se pudo conectar'], [400, 'Datos inválidos'], [404, 'No existe'], [500, 'No se pudo completar']] as const) {
  it(`traduce error ${status}, termina carga y conserva catálogo`, () => {
   api.listar.and.returnValue(throwError(() => new HttpErrorResponse({status})));
   vm.libros.set([libro]); vm.cargar(); expect(vm.error()).toContain(mensaje);
   expect(vm.ocupado()).toBeFalse(); expect(vm.libros()).toEqual([libro]); expect(vm.mensaje()).toBe('');
  });
 }
 for (const id of [null, 10]) {
  it(`no altera datos ni ejecuta callback al fallar guardar con ID ${id}`, () => {
   const fallo = throwError(() => new HttpErrorResponse({status: 400}));
   api.crear.and.returnValue(fallo); api.actualizar.and.returnValue(fallo);
   vm.libros.set([libro]); vm.seleccionado.set(libro); const done = jasmine.createSpy(); vm.guardar(id, input, done);
   expect(vm.libros()).toEqual([libro]); expect(vm.seleccionado()).toEqual(libro);
   expect(done).not.toHaveBeenCalled(); expect(vm.ocupado()).toBeFalse(); expect(vm.mensaje()).toBe('');
  });
 }
 it('eliminación fallida conserva catálogo y detalle', () => {
  api.eliminar.and.returnValue(throwError(() => new HttpErrorResponse({status: 500})));
  vm.libros.set([libro]); vm.seleccionado.set(libro); vm.eliminar(10);
  expect(vm.libros()).toEqual([libro]); expect(vm.seleccionado()).toEqual(libro); expect(vm.mensaje()).toBe('');
 });
 it('consulta fallida no invoca callback ni mantiene un detalle obsoleto', () => {
  api.obtener.and.returnValue(throwError(() => new HttpErrorResponse({status: 404})));
  vm.seleccionado.set(libro); const done = jasmine.createSpy(); vm.buscar(99, done);
  expect(done).not.toHaveBeenCalled(); expect(vm.seleccionado()).toBeNull();
 });
 it('permite reintentar después de una falla y limpia el error', () => {
  api.listar.and.returnValues(throwError(() => new HttpErrorResponse({status: 0})), of([libro]));
  vm.cargar(); expect(vm.error()).not.toBe(''); vm.cargar(); expect(vm.error()).toBe(''); expect(vm.libros()).toEqual([libro]);
 });
});
