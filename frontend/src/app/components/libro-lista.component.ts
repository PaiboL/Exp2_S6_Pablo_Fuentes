import { Component, input, output } from '@angular/core';
import { Libro } from '../models/libro';
@Component({selector:'app-libro-lista',standalone:true,template:`
 <div class="table-scroll"><table><thead><tr><th>ID</th><th>Título</th><th>Autor</th><th>Año</th><th>Género</th><th>Acciones</th></tr></thead>
 <tbody>@for(libro of libros(); track libro.id){<tr>
 <td class="muted">{{libro.id}}</td><td class="book-title">{{libro.titulo}}</td><td>{{libro.autor}}</td><td>{{libro.anioPublicacion}}</td><td><span class="tag">{{libro.genero}}</span></td>
 <td><div class="actions"><button type="button" class="text-button" [disabled]="ocupado()" (click)="ver.emit(libro.id)" [attr.aria-label]="'Ver '+libro.titulo">Ver</button><button type="button" class="text-button" [disabled]="ocupado()" (click)="editar.emit(libro.id)" [attr.aria-label]="'Editar '+libro.titulo">Editar</button><button type="button" class="text-button danger" [disabled]="ocupado()" (click)="eliminar.emit(libro)" [attr.aria-label]="'Eliminar '+libro.titulo">Eliminar</button></div></td>
 </tr>}@empty{<tr><td colspan="6" class="empty">No hay libros cargados. Puedes actualizar el catálogo o registrar un libro.</td></tr>}</tbody></table></div>`})
export class LibroListaComponent {
 libros=input.required<Libro[]>();ocupado=input(false);
 ver=output<number>();editar=output<number>();eliminar=output<Libro>();
}
