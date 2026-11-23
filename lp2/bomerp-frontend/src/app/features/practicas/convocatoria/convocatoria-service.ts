import { environment } from '../../../../environments/environment';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Convocatoria, ConvocatoriaCarrera, Postulacion } from './convocatoria.model';

@Injectable({ providedIn: 'root' })
export class ConvocatoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiBaseUrl}/api/v1/convocatorias`;
  listar(): Observable<Convocatoria[]> { return this.http.get<Convocatoria[]>(this.url); }
  crear(datos: any): Observable<Convocatoria> { return this.http.post<Convocatoria>(this.url, datos); }
  agregarCarrera(id: number, datos: any): Observable<ConvocatoriaCarrera> { return this.http.post<ConvocatoriaCarrera>(`${this.url}/${id}/carreras`, datos); }
  listarCarreras(id: number): Observable<ConvocatoriaCarrera[]> { return this.http.get<ConvocatoriaCarrera[]>(`${this.url}/${id}/carreras`); }
  postular(id: number, datos: any): Observable<Postulacion> { return this.http.post<Postulacion>(`${this.url}/${id}/postulaciones`, datos); }
  listarPostulaciones(id: number): Observable<Postulacion[]> { return this.http.get<Postulacion[]>(`${this.url}/${id}/postulaciones`); }
  cambiarEstado(id: number, estado: string): Observable<Postulacion> { return this.http.patch<Postulacion>(`${this.url}/postulaciones/${id}/estado`, { estado }); }
}