import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CriterioEvaluacion, CriterioEvaluacionRequest } from './criterio.model';

@Injectable({ providedIn: 'root' })
export class CriterioEvaluacionService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/criterios-evaluacion`;

  listar(): Observable<CriterioEvaluacion[]> { return this.http.get<CriterioEvaluacion[]>(this.url); }
  crear(d: CriterioEvaluacionRequest): Observable<CriterioEvaluacion> { return this.http.post<CriterioEvaluacion>(this.url, d); }
  actualizar(id: number, d: CriterioEvaluacionRequest): Observable<CriterioEvaluacion> { return this.http.put<CriterioEvaluacion>(`${this.url}/${id}`, d); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}