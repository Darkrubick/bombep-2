import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SeguimientoPractica } from './practica-detalle.model';

@Injectable({ providedIn: 'root' })
export class SeguimientoPracticaService {
  private readonly http = inject(HttpClient);
  private base(id: number) { return `http://localhost:8080/api/v1/practicas/${id}/seguimientos`; }

  listar(practicaId: number): Observable<SeguimientoPractica[]> {
    return this.http.get<SeguimientoPractica[]>(this.base(practicaId));
  }

  crear(practicaId: number, datos: any): Observable<SeguimientoPractica> {
    return this.http.post<SeguimientoPractica>(this.base(practicaId), datos);
  }

  eliminar(practicaId: number, segId: number): Observable<void> {
    return this.http.delete<void>(`${this.base(practicaId)}/${segId}`);
  }
}