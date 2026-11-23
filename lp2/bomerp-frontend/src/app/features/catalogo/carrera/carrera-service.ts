import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Carrera, CarreraRequest } from './carrera.model';

@Injectable({
  providedIn: 'root',
})
export class CarreraService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/carreras`;

  listar(): Observable<Carrera[]> {
    return this.http.get<Carrera[]>(this.url);
  }

  obtener(id: number): Observable<Carrera> {
    return this.http.get<Carrera>(`${this.url}/${id}`);
  }

  crear(datos: CarreraRequest): Observable<Carrera> {
    return this.http.post<Carrera>(this.url, datos);
  }

  actualizar(id: number, datos: CarreraRequest): Observable<Carrera> {
    return this.http.put<Carrera>(`${this.url}/${id}`, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}