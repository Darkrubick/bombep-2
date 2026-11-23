import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Practica, PracticaRequest } from './practica.model';

@Injectable({ providedIn: 'root' })
export class PracticaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/practicas`;

  listar(): Observable<Practica[]> {
    return this.http.get<Practica[]>(this.url);
  }

  obtener(id: number): Observable<Practica> {
    return this.http.get<Practica>(`${this.url}/${id}`);
  }

  crear(datos: PracticaRequest): Observable<Practica> {
    return this.http.post<Practica>(this.url, datos);
  }

  iniciar(id: number): Observable<Practica> {
    return this.http.patch<Practica>(`${this.url}/${id}/iniciar`, {});
  }

  finalizar(id: number): Observable<Practica> {
    return this.http.patch<Practica>(`${this.url}/${id}/finalizar`, {});
  }

  anular(id: number): Observable<Practica> {
    return this.http.patch<Practica>(`${this.url}/${id}/anular`, {});
  }

  generarCartaPdf(id: number): Observable<{ archivoUrl: string; nombre: string }> {
    return this.http.post<{ archivoUrl: string; nombre: string }>(`${environment.apiBaseUrl}/api/v1/documentos/pdf/carta-presentacion/${id}`, {});
  }

  generarActaPdf(id: number): Observable<{ archivoUrl: string; nombre: string }> {
    return this.http.post<{ archivoUrl: string; nombre: string }>(`${environment.apiBaseUrl}/api/v1/documentos/pdf/acta-cierre/${id}`, {});
  }

  generarConstanciaPdf(id: number): Observable<{ archivoUrl: string; nombre: string }> {
    return this.http.post<{ archivoUrl: string; nombre: string }>(`${environment.apiBaseUrl}/api/v1/documentos/pdf/constancia/${id}`, {});
  }
}