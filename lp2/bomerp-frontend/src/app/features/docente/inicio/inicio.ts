import { environment } from '../../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { keycloak } from '../../../core/auth/keycloak';

interface Asistencia { id: number; fecha: string; estado: string; estadoAprobacion: string; }
interface Practica { id: number; estado: string; }

@Component({
  selector: 'app-docente-inicio',
  imports: [CommonModule, RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class DocenteInicio {
  private readonly http = inject(HttpClient);
  readonly nombre = keycloak.tokenParsed?.['name'] || keycloak.tokenParsed?.['preferred_username'] || 'Docente';
  readonly asistencias = signal<Asistencia[]>([]);
  readonly practicas = signal<Practica[]>([]);
  readonly cargando = signal(true);

  readonly resumen = computed(() => {
    const a = this.asistencias();
    const hoy = new Date().toISOString().substring(0, 10);
    return {
      total: a.length,
      hoy: a.filter(x => x.fecha.startsWith(hoy)).length,
      pendientes: a.filter(x => x.estadoAprobacion === 'PENDIENTE').length,
      aprobadas: a.filter(x => x.estadoAprobacion === 'APROBADA').length,
      rechazadas: a.filter(x => x.estadoAprobacion === 'RECHAZADA').length,
    };
  });

  readonly practicasEnCurso = computed(() => this.practicas().filter(p => p.estado === 'EN_CURSO').length);

  constructor() {
    this.http.get<Asistencia[]>(`${environment.apiBaseUrl}/api/v1/asistencias`).subscribe({
      next: a => { this.asistencias.set(a); this.cargando.set(false); },
      error: () => { this.asistencias.set([]); this.cargando.set(false); },
    });
    this.http.get<Practica[]>(`${environment.apiBaseUrl}/api/v1/practicas`).subscribe({
      next: p => this.practicas.set(p),
      error: () => this.practicas.set([]),
    });
  }
}
