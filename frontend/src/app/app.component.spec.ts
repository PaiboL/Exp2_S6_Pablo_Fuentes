import { TestBed, ComponentFixture } from '@angular/core/testing';
import { signal } from '@angular/core';
import { AppComponent } from './app.component';
import { BibliotecaFacade } from './services/biblioteca.facade';
import { Libro } from './models/libro';

describe('AppComponent: formularios y acciones', () => {
 let fixture: ComponentFixture<AppComponent>; let app: AppComponent; let vm: any;
 const libro: Libro = {id: 7, titulo: 'Cien años', autor: 'Gabriel', anioPublicacion: 1967, genero: 'Novela'};
 beforeEach(async () => {
  vm = {libros: signal([libro]), seleccionado: signal<Libro|null>(null), ocupado: signal(false), error: signal(''), mensaje: signal(''),
   cargar: jasmine.createSpy(), buscar: jasmine.createSpy(), guardar: jasmine.createSpy(), eliminar: jasmine.createSpy()};
  await TestBed.configureTestingModule({imports: [AppComponent], providers: [{provide: BibliotecaFacade, useValue: vm}]}).compileComponents();
  fixture = TestBed.createComponent(AppComponent); app = fixture.componentInstance; fixture.detectChanges();
 });
 it('carga el catálogo al iniciar', () => {expect(vm.cargar).toHaveBeenCalledTimes(1);});
 it('actualiza el catálogo al pulsar Actualizar', () => {fixture.nativeElement.querySelector('.section-head button').click(); expect(vm.cargar).toHaveBeenCalledTimes(2);});
 for (const valor of ['', '0', '-1', '1.5', 'abc']) {
  it(`rechaza búsqueda inválida: "${valor}"`, () => {
   app.busqueda.setValue(valor); app.buscar(); fixture.detectChanges(); expect(vm.buscar).not.toHaveBeenCalled();
   expect(app.busqueda.touched).toBeTrue(); expect(fixture.nativeElement.textContent).toContain('Ingresa un ID entero');
  });
 }
 it('convierte el ID de búsqueda y consulta desde el formulario', () => {
  app.busqueda.setValue('7'); fixture.nativeElement.querySelector('.search').dispatchEvent(new Event('submit', {cancelable: true}));
  expect(vm.buscar).toHaveBeenCalledOnceWith(7);
 });
 it('marca campos inválidos y no guarda', () => {
  app.form.controls.anioPublicacion.setValue(0); app.guardar(); fixture.detectChanges();
  expect(vm.guardar).not.toHaveBeenCalled(); expect(Object.values(app.form.controls).every(c => c.touched)).toBeTrue();
  expect(fixture.nativeElement.querySelectorAll('.form-panel .field-error').length).toBe(4);
 });
 for (const [campo, limite] of [['titulo', 200], ['autor', 120], ['genero', 80]] as const) {
  for (const [caso, valor] of [['vacío', ''], ['espacios', '   '], ['exceso', 'x'.repeat(limite + 1)]] as const) {
   it(`rechaza ${campo}: ${caso}`, () => {app.form.patchValue(libro); app.form.controls[campo].setValue(valor); expect(app.form.valid).toBeFalse(); app.guardar(); expect(vm.guardar).not.toHaveBeenCalled();});
  }
  it(`acepta ${campo} en su longitud máxima`, () => {app.form.patchValue(libro); app.form.controls[campo].setValue('x'.repeat(limite)); expect(app.form.valid).toBeTrue();});
 }
 for (const valor of [0, -1, 2020.5]) {
  it(`rechaza año ${valor}`, () => {app.form.patchValue(libro); app.form.controls.anioPublicacion.setValue(valor); expect(app.form.valid).toBeFalse();});
 }
 it('rechaza años futuros', () => {app.form.patchValue(libro); app.form.controls.anioPublicacion.setValue(app.anioActual + 1); expect(app.form.valid).toBeFalse();});
 it('acepta ambos límites del año', () => {
  app.form.patchValue(libro); for (const value of [1, app.anioActual]) {app.form.controls.anioPublicacion.setValue(value); expect(app.form.valid).toBeTrue();}
 });
 it('recorta textos y espera confirmación antes de limpiar el formulario', () => {
  app.form.setValue({titulo: '  Libro  ', autor: '  Autor ', genero: ' Ensayo ', anioPublicacion: 2000}); app.guardar();
  expect(vm.guardar).toHaveBeenCalledOnceWith(null, {titulo: 'Libro', autor: 'Autor', genero: 'Ensayo', anioPublicacion: 2000}, jasmine.any(Function));
  expect(app.form.controls.titulo.value).toBe('  Libro  '); vm.guardar.calls.mostRecent().args[2]();
  expect(app.form.controls.titulo.value).toBe(''); expect(app.form.controls.anioPublicacion.value).toBe(app.anioActual);
 });
 it('edita solamente con el libro confirmado y enfoca el título', () => {
  const input = fixture.nativeElement.querySelector('#titulo'); const focus = spyOn(input, 'focus');
  app.editar(7); expect(app.editando).toBeNull(); expect(vm.buscar).toHaveBeenCalledWith(7, jasmine.any(Function));
  vm.buscar.calls.mostRecent().args[1](libro); fixture.detectChanges();
  expect(app.editando).toBe(7); expect(app.form.getRawValue()).toEqual({titulo: libro.titulo, autor: libro.autor, anioPublicacion: libro.anioPublicacion, genero: libro.genero});
  expect(focus).toHaveBeenCalled(); expect(fixture.nativeElement.textContent).toContain('Guardar cambios');
  app.guardar(); expect(vm.guardar.calls.mostRecent().args[0]).toBe(7);
 });
 it('tolera que el campo no esté en el documento al preparar la edición', () => {
  spyOn(document, 'getElementById').and.returnValue(null); app.editar(7); vm.buscar.calls.mostRecent().args[1](libro); expect(app.editando).toBe(7);
 });
 it('cancelar edición limpia estado y validaciones', () => {
  app.editando = 7; app.form.patchValue(libro); app.form.markAllAsTouched(); app.limpiar();
  expect(app.editando).toBeNull(); expect(app.form.controls.titulo.value).toBe(''); expect(app.form.touched).toBeFalse();
 });
 it('confirmar sin selección no elimina', () => {app.confirmarEliminar(); expect(vm.eliminar).not.toHaveBeenCalled();});
 it('confirmar elimina el libro y cancela su edición', () => {
  app.editando = 7; app.form.patchValue(libro); app.pendiente = libro; fixture.detectChanges();
  expect(fixture.nativeElement.querySelector('[role="alertdialog"]')).not.toBeNull();
  fixture.nativeElement.querySelector('.danger-solid').click(); expect(vm.eliminar).toHaveBeenCalledOnceWith(7);
  expect(app.pendiente).toBeNull(); expect(app.editando).toBeNull(); expect(app.form.controls.titulo.value).toBe('');
 });
 it('eliminar otro libro conserva el formulario en edición', () => {
  app.editando = 99; app.form.patchValue(libro); app.pendiente = libro; app.confirmarEliminar();
  expect(app.editando).toBe(99); expect(app.form.controls.titulo.value).toBe(libro.titulo);
 });
 it('cancelar el diálogo no llama a eliminar', () => {
  app.pendiente = libro; fixture.detectChanges(); fixture.nativeElement.querySelector('.confirm .secondary').click(); fixture.detectChanges();
  expect(app.pendiente).toBeNull(); expect(vm.eliminar).not.toHaveBeenCalled(); expect(fixture.nativeElement.querySelector('[role="alertdialog"]')).toBeNull();
 });
 it('propaga las acciones del listado', () => {
  const buttons = fixture.nativeElement.querySelectorAll('app-libro-lista button');
  buttons[0].click(); expect(vm.buscar).toHaveBeenCalledWith(7);
  buttons[1].click(); expect(vm.buscar).toHaveBeenCalledWith(7, jasmine.any(Function));
  buttons[2].click(); expect(app.pendiente).toEqual(libro);
 });
 it('muestra y cierra el detalle seleccionado', () => {
  vm.seleccionado.set(libro); fixture.detectChanges(); expect(fixture.nativeElement.querySelector('.detail').textContent).toContain(libro.titulo);
  fixture.nativeElement.querySelector('.detail button').click(); fixture.detectChanges(); expect(vm.seleccionado()).toBeNull(); expect(fixture.nativeElement.querySelector('.detail')).toBeNull();
 });
 it('presenta error, éxito y progreso; bloquea controles durante la carga', () => {
  vm.error.set('Error controlado'); vm.mensaje.set('Operación confirmada'); vm.ocupado.set(true); fixture.detectChanges();
  expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('Error controlado');
  expect(fixture.nativeElement.textContent).toContain('Operación confirmada'); expect(fixture.nativeElement.textContent).toContain('Procesando solicitud');
  expect(fixture.nativeElement.querySelector('fieldset').disabled).toBeTrue(); expect(fixture.nativeElement.querySelector('.search button').disabled).toBeTrue();
 });
});
