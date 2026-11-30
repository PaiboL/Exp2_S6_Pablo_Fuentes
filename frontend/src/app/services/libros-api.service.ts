import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Libro, LibroInput } from '../models/libro';
import { environment } from '../../environments/environment';
@Injectable({providedIn:'root'})
export class LibrosApiService {
 private readonly http = inject(HttpClient);
 private readonly url = environment.apiUrl;
 listar(): Observable<Libro[]> { return this.http.get<Libro[]>(this.url); }
 obtener(id:number): Observable<Libro> { return this.http.get<Libro>(`${this.url}/${id}`); }
 crear(libro:LibroInput): Observable<Libro> { return this.http.post<Libro>(this.url, libro); }
 actualizar(id:number, libro:LibroInput): Observable<Libro> { return this.http.put<Libro>(`${this.url}/${id}`, libro); }
 eliminar(id:number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}
