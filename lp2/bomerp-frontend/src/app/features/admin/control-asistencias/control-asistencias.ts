import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Asistencia } from '../../asistencia/asistencia';
import { Aprobacion } from '../../asistencia/aprobacion';

@Component({
  selector: 'app-control-asistencias',
  standalone: true,
  imports: [CommonModule, FormsModule, Asistencia, Aprobacion],
  templateUrl: './control-asistencias.html',
  styleUrl: './control-asistencias.css',
})
export class ControlAsistencias {
  private readonly http = inject(HttpClient);
  protected readonly tab = signal('pendientes');
  protected readonly justificaciones = signal<any[]>([]);

  constructor() { this.cargarJustificaciones(); }
  cargarJustificaciones(): void {
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/justificaciones`).subscribe({ next: r => this.justificaciones.set(r), error: () => {} });
  }
  aceptar(id: number): void { this.http.post(`${environment.apiBaseUrl}/api/v1/justificaciones/${id}/aceptar`, null).subscribe({ next: () => this.cargarJustificaciones() }); }
  rechazar(id: number): void { this.http.post(`${environment.apiBaseUrl}/api/v1/justificaciones/${id}/rechazar`, null).subscribe({ next: () => this.cargarJustificaciones() }); }
}