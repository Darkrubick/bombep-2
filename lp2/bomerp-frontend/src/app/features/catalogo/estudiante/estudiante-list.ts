import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EstudianteService } from './estudiante-service';
import { Estudiante, EstudianteRequest } from './estudiante.model';
import { CarreraService } from '../carrera/carrera-service';
import { Carrera } from '../carrera/carrera.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-estudiante-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './estudiante-list.html',
  styleUrl: './estudiante-list.css',
})
export class EstudianteList {
  private readonly service = inject(EstudianteService);
  private readonly carreraService = inject(CarreraService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly estudiantes = signal<Estudiante[]>([]);
  protected readonly carreras = signal<Carrera[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: EstudianteRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.estudiantes();
    return this.estudiantes().filter(e =>
      e.codigo.toLowerCase().includes(q) ||
      e.nombre.toLowerCase().includes(q) ||
      (e.email ?? '').toLowerCase().includes(q) ||
      (e.carreraNombre ?? '').toLowerCase().includes(q));
  });

  constructor() {
    this.cargar();
    this.carreraService.listar().subscribe({ next: c => this.carreras.set(c) });
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.service.listar().subscribe({
      next: d => { this.estudiantes.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar los estudiantes.'); this.cargando.set(false); },
    });
  }

  protected abrirNuevo(): void {
    this.form = this.vacio();
    this.editandoId.set(null);
    this.modalAbierto.set(true);
  }

  protected abrirEditar(e: Estudiante): void {
    this.form = {
      codigo: e.codigo, nombre: e.nombre, email: e.email ?? '',
      carreraId: e.carreraId, estado: e.estado, password: null,
    };
    this.editandoId.set(e.id);
    this.modalAbierto.set(true);
  }

  protected cerrar(): void { this.modalAbierto.set(false); }

  protected guardar(): void {
    if (this.guardando()) return;
    const editando = this.editandoId();
    const payload: EstudianteRequest = {
      ...this.form,
      password: editando == null ? this.form.password : null,
    };
    this.guardando.set(true);
    const obs = editando == null
      ? this.service.crear(payload)
      : this.service.actualizar(editando, payload);
    obs.subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); },
      error: e => {
        this.guardando.set(false);
        this.error.set(e?.error?.message ?? 'No se pudo guardar el estudiante.');
      },
    });
  }

  protected async eliminar(e: Estudiante): Promise<void> {
    const ok = await this.confirmacion.confirmar('estudiante', e.nombre);
    if (!ok) return;
    this.service.eliminar(e.id).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudo eliminar el estudiante.'),
    });
  }

  private vacio(): EstudianteRequest {
    return { nombre: '', email: '', carreraId: null, estado: 'ACTIVO', password: '' };
  }
}
