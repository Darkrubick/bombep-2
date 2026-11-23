import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DocenteService } from './docente-service';
import { Docente, DocenteRequest } from './docente.model';
import { CarreraService } from '../carrera/carrera-service';
import { Carrera } from '../carrera/carrera.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-docente-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './docente-list.html',
  styleUrl: './docente-list.css',
})
export class DocenteList {
  private readonly service = inject(DocenteService);
  private readonly carreraService = inject(CarreraService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly docentes = signal<Docente[]>([]);
  protected readonly carreras = signal<Carrera[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: DocenteRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.docentes();
    return this.docentes().filter(d =>
      d.codigo.toLowerCase().includes(q) ||
      d.nombre.toLowerCase().includes(q) ||
      (d.email ?? '').toLowerCase().includes(q) ||
      (d.carreraNombre ?? '').toLowerCase().includes(q));
  });

  constructor() {
    this.cargar();
    this.carreraService.listar().subscribe({ next: c => this.carreras.set(c) });
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.service.listar().subscribe({
      next: d => { this.docentes.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar los docentes.'); this.cargando.set(false); },
    });
  }

  protected abrirNuevo(): void {
    this.form = this.vacio();
    this.editandoId.set(null);
    this.modalAbierto.set(true);
  }

  protected abrirEditar(d: Docente): void {
    this.form = {
      codigo: d.codigo, nombre: d.nombre, email: d.email ?? '',
      carreraId: d.carreraId, estado: d.estado, password: null,
    };
    this.editandoId.set(d.id);
    this.modalAbierto.set(true);
  }

  protected cerrar(): void { this.modalAbierto.set(false); }

  protected guardar(): void {
    if (this.guardando()) return;
    const editando = this.editandoId();
    const payload: DocenteRequest = {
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
        this.error.set(e?.error?.message ?? 'No se pudo guardar el docente.');
      },
    });
  }

  protected async eliminar(d: Docente): Promise<void> {
    const ok = await this.confirmacion.confirmar('docente', d.nombre);
    if (!ok) return;
    this.service.eliminar(d.id).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudo eliminar el docente.'),
    });
  }

  private vacio(): DocenteRequest {
    return { nombre: '', email: '', carreraId: null, estado: 'ACTIVO', password: '' };
  }
}
