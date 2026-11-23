import { environment } from '../../../../environments/environment';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-docente-evaluaciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './evaluaciones.html',
  styleUrl: './evaluaciones.css',
})
export class DocenteEvaluaciones implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly route = inject(ActivatedRoute);

  protected readonly practicantes = signal<any[]>([]);
  protected readonly criterios = signal<any[]>([]);
  protected readonly seleccionado = signal<any>(null);
  protected readonly cargando = signal(true);
  protected readonly guardando = signal(false);
  protected readonly cerrando = signal(false);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');

  protected puntajes: Record<number, number> = {};
  protected comentarios: Record<number, string> = {};

  protected readonly puntajeTotal = computed(() => {
    let total = 0;
    for (const c of this.criterios()) {
      total += Number(this.puntajes[c.id] || 0);
    }
    return total;
  });

  protected readonly puntajeMaximoTotal = computed(() => {
    return this.criterios().reduce((acc, c) => acc + (c.puntajeMaximo || 20), 0);
  });

  ngOnInit() {
    this.cargarPracticantes();
  }

  cargarPracticantes(): void {
    this.cargando.set(true);
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/docente/evaluaciones/practicantes`).subscribe({
      next: r => {
        this.practicantes.set(r);
        this.cargando.set(false);
        const qPracticaId = this.route.snapshot.queryParams['practicaId'];
        if (qPracticaId) {
          const match = r.find(p => String(p.practicaId) === String(qPracticaId));
          if (match) this.seleccionar(match);
        }
      },
      error: () => {
        this.error.set('No se pudo cargar la lista de practicantes.');
        this.cargando.set(false);
      }
    });
  }

  onPracticanteChange(event: Event): void {
    const val = (event.target as HTMLSelectElement).value;
    if (!val) {
      this.seleccionado.set(null);
      this.criterios.set([]);
      return;
    }
    const p = this.practicantes().find(x => String(x.practicaId) === val);
    if (p) this.seleccionar(p);
  }

  seleccionar(p: any): void {
    this.seleccionado.set(p);
    this.error.set('');
    this.mensaje.set('');
    this.puntajes = {};
    this.comentarios = {};

    const modId = p.modalidadId || 1;
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/docente/evaluaciones/criterios?modalidadId=${modId}`).subscribe({
      next: crit => {
        this.criterios.set(crit);
        this.cargarEvaluacionesPrevias(p.practicaId);
      },
      error: () => this.criterios.set([])
    });
  }

  private cargarEvaluacionesPrevias(practicaId: number): void {
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/docente/evaluaciones/${practicaId}`).subscribe({
      next: prev => {
        if (prev && prev.length) {
          for (const item of prev) {
            this.puntajes[item.criterioId] = item.puntaje;
            if (item.comentarios) this.comentarios[item.criterioId] = item.comentarios;
          }
        }
      },
      error: () => {}
    });
  }

  guardar(): void {
    const p = this.seleccionado();
    if (!p) return;
    if (this.criterios().length === 0) {
      this.error.set('No hay criterios configurados para evaluar esta práctica.');
      return;
    }

    this.guardando.set(true);
    this.error.set('');
    this.mensaje.set('');

    const detalles = this.criterios().map(c => ({
      criterioId: c.id,
      puntaje: this.puntajes[c.id] || 0,
      comentarios: this.comentarios[c.id] || ''
    }));

    this.http.post(`${environment.apiBaseUrl}/api/v1/docente/evaluaciones/${p.practicaId}`, { detalles }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.mensaje.set('Evaluación guardada correctamente.');
        this.cargarEvaluacionesPrevias(p.practicaId);
        setTimeout(() => this.mensaje.set(''), 4000);
      },
      error: () => {
        this.guardando.set(false);
        this.error.set('No se pudo guardar la evaluación. Comprueba los datos.');
      }
    });
  }

  cerrar(): void {
    const p = this.seleccionado();
    if (!p) return;
    if (!confirm(`¿Estás seguro de emitir el acta final y cerrar la práctica de ${p.estudianteNombre}? Esta acción marcará la práctica como FINALIZADA.`)) return;

    this.cerrando.set(true);
    this.error.set('');

    this.http.post(`${environment.apiBaseUrl}/api/v1/docente/evaluaciones/${p.practicaId}/cerrar`, {}).subscribe({
      next: () => {
        this.cerrando.set(false);
        this.mensaje.set('Práctica cerrada y Acta de Culminación emitida.');
        p.estado = 'FINALIZADA';
        this.cargarPracticantes();
      },
      error: () => {
        this.cerrando.set(false);
        this.error.set('No se pudo cerrar la práctica. Verifica si faltan requisitos.');
      }
    });
  }

  descargarActaPdf(): void {
    const p = this.seleccionado();
    if (!p) return;
    this.http.post<{ archivoUrl: string; nombre: string }>(`${environment.apiBaseUrl}/api/v1/documentos/pdf/acta-cierre/${p.practicaId}`, {}).subscribe({
      next: res => {
        window.open(`${environment.apiBaseUrl}/api/v1/archivos/${res.archivoUrl}`, '_blank');
      },
      error: () => this.error.set('No se pudo generar el acta en PDF.')
    });
  }
}
