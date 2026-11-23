import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ModalidadPractica, ModalidadPracticaRequest } from './modalidad.model';

@Injectable({ providedIn: 'root' })
export class ModalidadPracticaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/modalidades-practica`;

  listar(): Observable<ModalidadPractica[]> { return this.http.get<ModalidadPractica[]>(this.url); }
  obtener(id: number): Observable<ModalidadPractica> { return this.http.get<ModalidadPractica>(`${this.url}/${id}`); }
  crear(d: ModalidadPracticaRequest): Observable<ModalidadPractica> { return this.http.post<ModalidadPractica>(this.url, d); }
  actualizar(id: number, d: ModalidadPracticaRequest): Observable<ModalidadPractica> { return this.http.put<ModalidadPractica>(`${this.url}/${id}`, d); }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}