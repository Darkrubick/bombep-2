import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Empresa, EmpresaRequest } from './empresa.model';

@Injectable({ providedIn: 'root' })
export class EmpresaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/empresas`;

  listar(): Observable<Empresa[]> { return this.http.get<Empresa[]>(this.url); }
  obtener(id: number): Observable<Empresa> { return this.http.get<Empresa>(`${this.url}/${id}`); }
  crear(datos: EmpresaRequest): Observable<Empresa> { return this.http.post<Empresa>(this.url, datos); }
  actualizar(id: number, datos: EmpresaRequest): Observable<Empresa> { return this.http.put<Empresa>(`${this.url}/${id}`, datos); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
  generarVacantes(id: number, cantidad: number): Observable<Empresa> { return this.http.post<Empresa>(`${this.url}/${id}/vacantes`, { cantidad }); }
}
