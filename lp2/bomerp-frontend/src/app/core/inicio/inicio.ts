import { environment } from '../../../environments/environment';
import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { CarreraService } from '../../features/catalogo/carrera/carrera-service';
import { EstudianteService } from '../../features/catalogo/estudiante/estudiante-service';
import { DocenteService } from '../../features/catalogo/docente/docente-service';
import { keycloak } from '../auth/keycloak';

interface Asistencia { id: number; fecha: string; estadoAprobacion: string; }
interface Practica { id: number; estado: string; }

@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio {
  private readonly http = inject(HttpClient);
  private readonly carreraService = inject(CarreraService);
  private readonly estudianteService = inject(EstudianteService);
  private readonly docenteService = inject(DocenteService);

  protected readonly esAdmin = keycloak.hasRealmRole('ADMIN');
  protected readonly esDocente = keycloak.hasRealmRole('DOCENTE');
  protected readonly usuario = keycloak.tokenParsed?.['name'] || keycloak.tokenParsed?.['preferred_username'] || 'Usuario';

  protected readonly totalCarreras = signal<number | null>(null);
  protected readonly carrerasActivas = signal<number | null>(null);
  protected readonly totalEstudiantes = signal<number | null>(null);
  protected readonly estudiantesActivos = signal<number | null>(null);
  protected readonly totalDocentes = signal<number | null>(null);

  protected readonly asistencias = signal<Asistencia[]>([]);
  protected readonly practicas = signal<Practica[]>([]);

  protected readonly cargando = signal(true);
  protected readonly error = signal(false);

  protected readonly asistenciasHoy = computed(() => {
    const hoy = new Date().toISOString().substring(0, 10);
    return this.asistencias().filter(a => a.fecha.startsWith(hoy)).length;
  });
  protected readonly pendientesAprobacion = computed(() =>
    this.asistencias().filter(a => a.estadoAprobacion === 'PENDIENTE').length);
  protected readonly aprobadas = computed(() =>
    this.asistencias().filter(a => a.estadoAprobacion === 'APROBADA').length);
  protected readonly rechazadas = computed(() =>
    this.asistencias().filter(a => a.estadoAprobacion === 'RECHAZADA').length);

  protected readonly practicasRegistradas = computed(() =>
    this.practicas().filter(p => p.estado === 'REGISTRADA').length);
  protected readonly practicasEnCurso = computed(() =>
    this.practicas().filter(p => p.estado === 'EN_CURSO').length);
  protected readonly practicasFinalizadas = computed(() =>
    this.practicas().filter(p => p.estado === 'FINALIZADA').length);

  constructor() {
    this.carreraService.listar().subscribe({
      next: c => {
        this.totalCarreras.set(c.length);
        this.carrerasActivas.set(c.filter(x => x.estado === 'ACTIVO').length);
        this.cargando.set(false);
      },
      error: () => { this.error.set(true); this.cargando.set(false); }
    });

    this.estudianteService.listar().subscribe({
      next: e => {
        this.totalEstudiantes.set(e.length);
        this.estudiantesActivos.set(e.filter(x => x.estado === 'ACTIVO').length);
      },
      error: () => { this.totalEstudiantes.set(null); }
    });

    if (this.esAdmin) {
      this.docenteService.listar().subscribe({
        next: d => this.totalDocentes.set(d.length),
        error: () => this.totalDocentes.set(null),
      });
    }

    if (this.esAdmin || this.esDocente) {
      this.http.get<Asistencia[]>(`${environment.apiBaseUrl}/api/v1/asistencias`).subscribe({
        next: a => this.asistencias.set(a),
        error: () => this.asistencias.set([]),
      });
    }

    this.http.get<Practica[]>(`${environment.apiBaseUrl}/api/v1/practicas`).subscribe({
      next: p => this.practicas.set(p),
      error: () => this.practicas.set([]),
    });
  }
}
