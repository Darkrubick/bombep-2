import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Convenio, ConvenioRequest } from './convenio.model';

@Injectable({ providedIn: 'root' })
export class ConvenioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/convenios`;

  listar(): Observable<Convenio[]> { return this.http.get<Convenio[]>(this.url); }
  obtener(id: number): Observable<Convenio> { return this.http.get<Convenio>(`${this.url}/${id}`); }
  crear(d: ConvenioRequest): Observable<Convenio> { return this.http.post<Convenio>(this.url, d); }
  actualizar(id: number, d: ConvenioRequest): Observable<Convenio> { return this.http.put<Convenio>(`${this.url}/${id}`, d); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}