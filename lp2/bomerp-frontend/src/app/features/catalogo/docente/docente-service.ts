import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Docente, DocenteRequest } from './docente.model';

@Injectable({ providedIn: 'root' })
export class DocenteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/docentes`;

  listar(): Observable<Docente[]> { return this.http.get<Docente[]>(this.url); }
  obtener(id: number): Observable<Docente> { return this.http.get<Docente>(`${this.url}/${id}`); }
  crear(datos: DocenteRequest): Observable<Docente> { return this.http.post<Docente>(this.url, datos); }
  actualizar(id: number, datos: DocenteRequest): Observable<Docente> { return this.http.put<Docente>(`${this.url}/${id}`, datos); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}
