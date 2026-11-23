import { environment } from '../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface ReporteFila {
  codigo: string;
  estudiante: string;
  total: number;
  presente: number;
  tardanza: number;
  ausente: number;
  aprobadas: number;
  pendientes: number;
  rechazadas: number;
  porcentajeAsistencia: number;
}

@Component({
  selector: 'app-reporte-asistencias',
  imports: [CommonModule, FormsModule],
  templateUrl: './reporte.html',
  styleUrl: './reporte.css',
})
export class ReporteAsistencias {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1/asistencias/reporte`;

  readonly datos = signal<ReporteFila[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly filtro = signal('');

  readonly filtradas = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.datos();
    return this.datos().filter(f =>
      f.codigo.toLowerCase().includes(q) ||
      f.estudiante.toLowerCase().includes(q));
  });

  readonly promedio = computed(() => {
    const d = this.datos();
    if (d.length === 0) return 0;
    const sum = d.reduce((acc, f) => acc + f.porcentajeAsistencia, 0);
    return Math.round(sum * 10 / d.length) / 10;
  });

  constructor() { this.cargar(); }

  cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.http.get<ReporteFila[]>(this.api).subscribe({
      next: r => { this.datos.set(r); this.cargando.set(false); },
      error: () => { this.error.set('No se pudo cargar el reporte.'); this.cargando.set(false); },
    });
  }

  exportarCsv(): void {
    const filas = this.filtradas();
    if (filas.length === 0) return;
    const cab = ['Código','Estudiante','Total','Presente','Tardanza','Ausente','Aprobadas','Pendientes','Rechazadas','% Asistencia'];
    const lineas = [cab.join(',')];
    for (const f of filas) {
      lineas.push([f.codigo, `"${f.estudiante}"`, f.total, f.presente, f.tardanza, f.ausente, f.aprobadas, f.pendientes, f.rechazadas, f.porcentajeAsistencia].join(','));
    }
    const blob = new Blob([lineas.join('\n')], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = `reporte-asistencias-${new Date().toISOString().substring(0,10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  nivel(pct: number): string {
    if (pct >= 85) return 'alto';
    if (pct >= 60) return 'medio';
    return 'bajo';
  }
}
