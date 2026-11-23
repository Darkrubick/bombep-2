import { environment } from '../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Registro {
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
  selector: 'app-asistencia',
  imports: [CommonModule, FormsModule],
  templateUrl: './asistencia.html',
  styleUrl: './asistencia.css',
})
export class Asistencia {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1/asistencias`;

  readonly registros = signal<Registro[]>([]);
  readonly error = signal('');
  readonly cargando = signal(true);
  readonly fotoModal = signal('');

  readonly filtroTexto = signal('');
  readonly filtroEstado = signal('');
  readonly filtroAprobacion = signal('');
  readonly filtroDesde = signal('');
  readonly filtroHasta = signal('');

  readonly filtrados = computed(() => {
    const q = this.filtroTexto().trim().toLowerCase();
    const est = this.filtroEstado();
    const apr = this.filtroAprobacion();
    const desde = this.filtroDesde();
    const hasta = this.filtroHasta();
    return this.registros().filter(r => {
      if (q && !r.codigo.toLowerCase().includes(q) && !r.estudiante.toLowerCase().includes(q)) return false;
      if (est && r.estado !== est) return false;
      if (apr && r.estadoAprobacion !== apr) return false;
      const fechaDia = r.fecha.substring(0, 10);
      if (desde && fechaDia < desde) return false;
      if (hasta && fechaDia > hasta) return false;
      return true;
    });
  });

  readonly resumen = computed(() => {
    const todos = this.registros();
    const hoy = new Date().toISOString().substring(0, 10);
    return {
      total: todos.length,
      hoy: todos.filter(r => r.fecha.startsWith(hoy)).length,
      pendientes: todos.filter(r => r.estadoAprobacion === 'PENDIENTE').length,
      aprobadas: todos.filter(r => r.estadoAprobacion === 'APROBADA').length,
      rechazadas: todos.filter(r => r.estadoAprobacion === 'RECHAZADA').length,
    };
  });

  constructor() { this.cargar(); }

  cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.http.get<Registro[]>(this.api).subscribe({
      next: r => { this.registros.set(r); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar las asistencias.'); this.cargando.set(false); },
    });
  }

  limpiarFiltros(): void {
    this.filtroTexto.set('');
    this.filtroEstado.set('');
    this.filtroAprobacion.set('');
    this.filtroDesde.set('');
    this.filtroHasta.set('');
  }

  verFoto(id: number): void {
    this.http.get(`${this.api}/${id}/foto`, { responseType: 'blob' }).subscribe({
      next: foto => {
        if (this.fotoModal()) URL.revokeObjectURL(this.fotoModal());
        this.fotoModal.set(URL.createObjectURL(foto));
      },
      error: () => this.error.set('No se pudo cargar la foto.'),
    });
  }

  cerrarFoto(): void {
    if (this.fotoModal()) { URL.revokeObjectURL(this.fotoModal()); this.fotoModal.set(''); }
  }
}
