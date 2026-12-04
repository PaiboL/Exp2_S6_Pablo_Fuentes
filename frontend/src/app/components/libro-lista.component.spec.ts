import { TestBed, ComponentFixture } from '@angular/core/testing';
import { LibroListaComponent } from './libro-lista.component';

describe('LibroListaComponent: presentación y eventos', () => {
 let fixture: ComponentFixture<LibroListaComponent>;
 const libro = {id: 7, titulo: 'Cien años', autor: 'Gabriel', anioPublicacion: 1967, genero: 'Novela'};
 beforeEach(async () => {
  await TestBed.configureTestingModule({imports: [LibroListaComponent]}).compileComponents();
  fixture = TestBed.createComponent(LibroListaComponent); fixture.componentRef.setInput('libros', [libro]); fixture.detectChanges();
 });
 it('presenta los cinco atributos del libro', () => {
  const cells = [...fixture.nativeElement.querySelectorAll('tbody td')].map((x: any) => x.textContent.trim());
  expect(cells.slice(0, 5)).toEqual(['7', 'Cien años', 'Gabriel', '1967', 'Novela']);
 });
 it('informa un catálogo vacío', () => {
  fixture.componentRef.setInput('libros', []); fixture.detectChanges();
  expect(fixture.nativeElement.textContent).toContain('No hay libros cargados'); expect(fixture.nativeElement.querySelectorAll('button').length).toBe(0);
 });
 for (const [index, event, expected] of [[0, 'ver', 7], [1, 'editar', 7], [2, 'eliminar', libro]] as const) {
  it(`emite ${event} con el dato del registro seleccionado`, () => {
   const emit = spyOn(fixture.componentInstance[event], 'emit');
   fixture.nativeElement.querySelectorAll('button')[index].click(); expect(emit).toHaveBeenCalledOnceWith(expected as never);
  });
 }
 it('deshabilita las tres acciones durante una solicitud', () => {
  fixture.componentRef.setInput('ocupado', true); fixture.detectChanges();
  const emit = spyOn(fixture.componentInstance.eliminar, 'emit');
  for (const button of fixture.nativeElement.querySelectorAll('button')) {expect(button.disabled).toBeTrue(); button.click();}
  expect(emit).not.toHaveBeenCalled();
 });
 it('actualiza las filas al recibir un nuevo catálogo', () => {
  fixture.componentRef.setInput('libros', [{...libro, titulo: 'Editado'}]); fixture.detectChanges();
  expect(fixture.nativeElement.textContent).toContain('Editado'); expect(fixture.nativeElement.textContent).not.toContain('Cien años');
 });
});
