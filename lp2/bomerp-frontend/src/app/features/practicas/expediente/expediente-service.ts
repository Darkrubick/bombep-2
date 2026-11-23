import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Expediente, ExpedienteRequest } from './expediente.model';

@Injectable({ providedIn: 'root' })
export class ExpedienteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/expedientes`;
  listar(): Observable<Expediente[]> { return this.http.get<Expediente[]>(this.url); }
  crear(datos: ExpedienteRequest): Observable<Expediente> { return this.http.post<Expediente>(this.url, datos); }
  actualizar(id: number, datos: ExpedienteRequest): Observable<Expediente> { return this.http.put<Expediente>(`${this.url}/${id}`, datos); }
  revisarItem(detalleId: number, estadoItem: string, observacion?: string | null): Observable<Expediente> {
    return this.http.patch<Expediente>(`${this.url}/items/${detalleId}/revisar?estadoItem=${estadoItem}${observacion ? '&observacion=' + encodeURIComponent(observacion) : ''}`, {});
  }
  activarPractica(id: number): Observable<void> { return this.http.post<void>(`${this.url}/${id}/activar-practica`, {}); }
}