import { environment } from '../../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { keycloak } from '../../../core/auth/keycloak';

interface Practica {
  id: number;
  estudianteNombre: string | null;
  carreraNombre: string | null;
  empresaNombre: string | null;
  docenteNombre: string | null;
  fechaInicio: string;
  fechaFin: string | null;
  estado: string;
  supervisor: string | null;
  observaciones: string | null;
}

interface Asistencia { id: number; fecha: string; estado: string; estadoAprobacion: string; }

@Component({
  selector: 'app-estudiante-inicio',
  imports: [CommonModule, RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class EstudianteInicio {
  private readonly http = inject(HttpClient);
  readonly nombre = keycloak.tokenParsed?.['name'] || 'Estudiante';
  readonly practica = signal<Practica | null>(null);
  readonly asistencias = signal<Asistencia[]>([]);
  readonly cargando = signal(true);

  readonly resumen = computed(() => {
    const a = this.asistencias();
    const hoy = new Date().toISOString().substring(0, 10);
    const aprobadas = a.filter(x => x.estadoAprobacion === 'APROBADA');
    const presentesAprobadas = aprobadas.filter(x => x.estado === 'PRESENTE' || x.estado === 'TARDANZA').length;
    return {
      total: a.length,
      hoy: a.some(x => x.fecha.startsWith(hoy)),
      pendientes: a.filter(x => x.estadoAprobacion === 'PENDIENTE').length,
      aprobadas: aprobadas.length,
      rechazadas: a.filter(x => x.estadoAprobacion === 'RECHAZADA').length,
      porcentaje: aprobadas.length === 0 ? 0 : Math.round(presentesAprobadas * 1000 / aprobadas.length) / 10,
    };
  });

  readonly diasTranscurridos = computed(() => {
    const p = this.practica();
    if (!p) return 0;
    const inicio = new Date(p.fechaInicio);
    const hoy = new Date();
    return Math.max(0, Math.floor((hoy.getTime() - inicio.getTime()) / 86400000));
  });

  constructor() {
    this.http.get<Practica>(`${environment.apiBaseUrl}/api/v1/practicas/mi-actual`).subscribe({
      next: p => { this.practica.set(p); this.cargando.set(false); },
      error: () => { this.practica.set(null); this.cargando.set(false); },
    });
    this.http.get<Asistencia[]>(`${environment.apiBaseUrl}/api/v1/asistencias/mias`).subscribe({
      next: a => this.asistencias.set(a),
      error: () => this.asistencias.set([]),
    });
  }
}
