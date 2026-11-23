import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DocumentoPractica } from './practica-detalle.model';

@Injectable({ providedIn: 'root' })
export class DocumentoPracticaService {
  private readonly http = inject(HttpClient);
  private base(id: number) { return `http://localhost:8080/api/v1/practicas/${id}/documentos`; }

  listar(practicaId: number): Observable<DocumentoPractica[]> {
    return this.http.get<DocumentoPractica[]>(this.base(practicaId));
  }

  crear(practicaId: number, datos: any): Observable<DocumentoPractica> {
    return this.http.post<DocumentoPractica>(this.base(practicaId), datos);
  }

  subir(practicaId: number, nombre: string, descripcion: string, estado: string, archivo: File): Observable<DocumentoPractica> {
    const form = new FormData();
    form.append('nombre', nombre);
    if (descripcion) form.append('descripcion', descripcion);
    if (estado) form.append('estado', estado);
    form.append('archivo', archivo);
    return this.http.post<DocumentoPractica>(`${this.base(practicaId)}/upload`, form);
  }

  eliminar(practicaId: number, docId: number): Observable<void> {
    return this.http.delete<void>(`${this.base(practicaId)}/${docId}`);
  }
}