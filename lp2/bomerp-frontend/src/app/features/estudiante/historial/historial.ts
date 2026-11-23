import { environment } from '../../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

interface Asistencia {
  id: number;
  codigo: string;
  estudiante: string;
  estado: string;
  fecha: string;
  estadoAprobacion: string;
  revisadoPor?: string;
  fechaRevision?: string;
}

@Component({
  selector: 'app-estudiante-historial',
  imports: [CommonModule],
  templateUrl: './historial.html',
  styleUrl: './historial.css',
})
export class EstudianteHistorial {
  private readonly http = inject(HttpClient);
  readonly datos = signal<Asistencia[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly fotoModal = signal('');

  constructor() {
    this.http.get<Asistencia[]>(`${environment.apiBaseUrl}/api/v1/asistencias/mias`).subscribe({
      next: a => { this.datos.set(a); this.cargando.set(false); },
      error: () => { this.error.set('No se pudo cargar tu historial.'); this.cargando.set(false); },
    });
  }

  verFoto(id: number): void {
    this.http.get(`${environment.apiBaseUrl}/api/v1/asistencias/${id}/foto`, { responseType: 'blob' }).subscribe({
      next: b => {
        if (this.fotoModal()) URL.revokeObjectURL(this.fotoModal());
        this.fotoModal.set(URL.createObjectURL(b));
      },
      error: () => this.error.set('No se pudo cargar la foto.'),
    });
  }

  cerrarFoto(): void {
    if (this.fotoModal()) { URL.revokeObjectURL(this.fotoModal()); this.fotoModal.set(''); }
  }
}
