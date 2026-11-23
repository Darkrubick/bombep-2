import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PeriodoAcademico, PeriodoAcademicoRequest } from './periodo.model';

@Injectable({ providedIn: 'root' })
export class PeriodoAcademicoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/periodos-academicos`;

  listar(): Observable<PeriodoAcademico[]> { return this.http.get<PeriodoAcademico[]>(this.url); }
  obtener(id: number): Observable<PeriodoAcademico> { return this.http.get<PeriodoAcademico>(`${this.url}/${id}`); }
  crear(d: PeriodoAcademicoRequest): Observable<PeriodoAcademico> { return this.http.post<PeriodoAcademico>(this.url, d); }
  actualizar(id: number, d: PeriodoAcademicoRequest): Observable<PeriodoAcademico> { return this.http.put<PeriodoAcademico>(`${this.url}/${id}`, d); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}