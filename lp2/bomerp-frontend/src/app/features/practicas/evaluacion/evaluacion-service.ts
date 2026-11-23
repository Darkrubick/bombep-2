import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Evaluacion, EvaluacionRequest } from './evaluacion.model';

@Injectable({ providedIn: 'root' })
export class EvaluacionService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/evaluaciones`;
  listar(): Observable<Evaluacion[]> { return this.http.get<Evaluacion[]>(this.url); }
  crear(datos: EvaluacionRequest): Observable<Evaluacion> { return this.http.post<Evaluacion>(this.url, datos); }
  actualizar(id: number, datos: EvaluacionRequest): Observable<Evaluacion> { return this.http.put<Evaluacion>(`${this.url}/${id}`, datos); }
  cerrar(id: number): Observable<Evaluacion> { return this.http.patch<Evaluacion>(`${this.url}/${id}/cerrar`, {}); }
  anular(id: number): Observable<Evaluacion> { return this.http.patch<Evaluacion>(`${this.url}/${id}/anular`, {}); }
}