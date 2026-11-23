import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ModalidadPracticaService } from './modalidad-service';
import { ModalidadPractica, ModalidadPracticaRequest } from './modalidad.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-modalidad-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './modalidad-list.html',
  styleUrl: './modalidad-list.css',
})
export class ModalidadList {
  private readonly service = inject(ModalidadPracticaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly modalidades = signal<ModalidadPractica[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: ModalidadPracticaRequest = this.vacio();

  protected readonly filtradas = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.modalidades();
    return this.modalidades().filter(m => m.nombre.toLowerCase().includes(q) || (m.descripcion ?? '').toLowerCase().includes(q));
  });

  constructor() { this.cargar(); }
  protected cargar(): void {
    this.cargando.set(true); this.error.set('');
    this.service.listar().subscribe({ next: d => { this.modalidades.set(d); this.cargando.set(false); }, error: () => { this.error.set('No se pudieron cargar las modalidades.'); this.cargando.set(false); } });
  }
  protected abrirNuevo(): void { this.form = this.vacio(); this.editandoId.set(null); this.modalAbierto.set(true); }
  protected abrirEditar(m: ModalidadPractica): void {
    this.form = { nombre: m.nombre, descripcion: m.descripcion ?? '', horasMinimasRequeridas: m.horasMinimasRequeridas, estado: m.estado };
    this.editandoId.set(m.id); this.modalAbierto.set(true);
  }
  protected cerrar(): void { this.modalAbierto.set(false); }
  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.nombre?.trim()) { this.error.set('El nombre es obligatorio.'); return; }
    const editando = this.editandoId();
    this.guardando.set(true);
    const obs = editando == null ? this.service.crear(this.form) : this.service.actualizar(editando, this.form);
    obs.subscribe({ next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); }, error: e => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar la modalidad.'); } });
  }
  protected async eliminar(m: ModalidadPractica): Promise<void> {
    const ok = await this.confirmacion.confirmar('modalidad', m.nombre);
    if (!ok) return;
    this.service.eliminar(m.id).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar la modalidad.') });
  }
  private vacio(): ModalidadPracticaRequest { return { nombre: '', descripcion: '', horasMinimasRequeridas: 0, estado: 'ACTIVO' }; }
}