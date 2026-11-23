import { environment } from '../../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Justificacion {
  id: number;
  codigoEstudiante: string;
  fecha: string;
  motivo: string;
  archivoNombre: string | null;
  estado: string;
  revisadoPor: string | null;
  comentario: string | null;
  fechaRegistro: string;
}

@Component({
  selector: 'app-estudiante-justificaciones',
  imports: [CommonModule, FormsModule],
  templateUrl: './justificaciones.html',
  styleUrl: './justificaciones.css',
})
export class EstudianteJustificaciones {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1/justificaciones`;

  readonly datos = signal<Justificacion[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly enviando = signal(false);

  fecha = new Date().toISOString().substring(0, 10);
  motivo = '';
  archivo: File | null = null;

  constructor() { this.cargar(); }

  cargar(): void {
    this.cargando.set(true);
    this.http.get<Justificacion[]>(`${this.api}/mias`).subscribe({
      next: d => { this.datos.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudo cargar tus justificaciones.'); this.cargando.set(false); },
    });
  }

  seleccionar(ev: Event): void {
    this.archivo = (ev.target as HTMLInputElement).files?.[0] ?? null;
  }

  enviar(form: HTMLFormElement): void {
    if (this.enviando()) return;
    if (!this.fecha || !this.motivo.trim()) {
      this.error.set('La fecha y el motivo son obligatorios.'); return;
    }
    this.enviando.set(true);
    this.error.set(''); this.mensaje.set('');
    const fd = new FormData();
    fd.append('fecha', this.fecha);
    fd.append('motivo', this.motivo.trim());
    if (this.archivo) fd.append('archivo', this.archivo);
    this.http.post(this.api, fd).subscribe({
      next: () => {
        this.enviando.set(false);
        this.mensaje.set('Justificación enviada. Está pendiente de revisión.');
        this.motivo = ''; this.archivo = null; form.reset();
        this.fecha = new Date().toISOString().substring(0, 10);
        this.cargar();
      },
      error: e => {
        this.enviando.set(false);
        this.error.set(e?.error?.message ?? 'No se pudo enviar la justificación.');
      },
    });
  }
}
