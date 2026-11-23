import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SupervisorEmpresa, SupervisorEmpresaRequest } from './supervisor.model';

@Injectable({ providedIn: 'root' })
export class SupervisorEmpresaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/supervisores-empresa`;

  listar(): Observable<SupervisorEmpresa[]> { return this.http.get<SupervisorEmpresa[]>(this.url); }
  obtener(id: number): Observable<SupervisorEmpresa> { return this.http.get<SupervisorEmpresa>(`${this.url}/${id}`); }
  crear(d: SupervisorEmpresaRequest): Observable<SupervisorEmpresa> { return this.http.post<SupervisorEmpresa>(this.url, d); }
  actualizar(id: number, d: SupervisorEmpresaRequest): Observable<SupervisorEmpresa> { return this.http.put<SupervisorEmpresa>(`${this.url}/${id}`, d); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}