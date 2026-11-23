import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PeriodoAcademicoService } from './periodo-service';
import { PeriodoAcademico, PeriodoAcademicoRequest } from './periodo.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-periodo-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './periodo-list.html',
  styleUrl: './periodo-list.css',
})
export class PeriodoList {
  private readonly service = inject(PeriodoAcademicoService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly periodos = signal<PeriodoAcademico[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: PeriodoAcademicoRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.periodos();
    return this.periodos().filter(p =>
      p.codigo.toLowerCase().includes(q) || p.nombre.toLowerCase().includes(q) || p.estado.toLowerCase().includes(q));
  });

  constructor() { this.cargar(); }

  protected cargar(): void {
    this.cargando.set(true); this.error.set('');
    this.service.listar().subscribe({
      next: d => { this.periodos.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar los periodos.'); this.cargando.set(false); },
    });
  }

  protected abrirNuevo(): void { this.form = this.vacio(); this.editandoId.set(null); this.modalAbierto.set(true); }
  protected abrirEditar(p: PeriodoAcademico): void {
    this.form = { codigo: p.codigo, nombre: p.nombre, fechaInicio: p.fechaInicio, fechaFin: p.fechaFin, esActual: p.esActual, estado: p.estado };
    this.editandoId.set(p.id); this.modalAbierto.set(true);
  }
  protected cerrar(): void { this.modalAbierto.set(false); }

  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.nombre?.trim()) { this.error.set('El nombre es obligatorio.'); return; }
    if (this.form.fechaFin <= this.form.fechaInicio) { this.error.set('La fecha fin debe ser mayor a la fecha inicio.'); return; }
    const editando = this.editandoId();
    this.guardando.set(true);
    const obs = editando == null ? this.service.crear(this.form) : this.service.actualizar(editando, this.form);
    obs.subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); },
      error: e => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar el periodo.'); },
    });
  }

  protected noDisponible(p: PeriodoAcademico): boolean {
    return p.estado === 'CERRADO' || p.fechaFin < new Date().toISOString().substring(0, 10);
  }
  protected async eliminar(p: PeriodoAcademico): Promise<void> {
    const ok = await this.confirmacion.confirmar('periodo', p.nombre);
    if (!ok) return;
    this.service.eliminar(p.id).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar el periodo.') });
  }

  private vacio(): PeriodoAcademicoRequest {
    return { nombre: '', fechaInicio: '', fechaFin: '', esActual: false, estado: 'ACTIVO' };
  }
}