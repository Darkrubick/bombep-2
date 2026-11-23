import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CriterioEvaluacionService } from './criterio-service';
import { CriterioEvaluacion, CriterioEvaluacionRequest } from './criterio.model';
import { ModalidadPracticaService } from '../modalidad/modalidad-service';
import { ModalidadPractica } from '../modalidad/modalidad.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-criterio-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './criterio-list.html',
  styleUrl: './criterio-list.css',
})
export class CriterioList {
  private readonly service = inject(CriterioEvaluacionService);
  private readonly modalidadService = inject(ModalidadPracticaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly criterios = signal<CriterioEvaluacion[]>([]);
  protected readonly modalidades = signal<ModalidadPractica[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: CriterioEvaluacionRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.criterios();
    return this.criterios().filter(c =>
      (c.nombreCriterio ?? '').toLowerCase().includes(q) || (c.modalidadNombre ?? '').toLowerCase().includes(q) ||
      (c.evaluadorRol ?? '').toLowerCase().includes(q));
  });

  constructor() {
    this.cargar();
    this.modalidadService.listar().subscribe({ next: m => this.modalidades.set(m) });
  }

  protected cargar(): void {
    this.cargando.set(true); this.error.set('');
    this.service.listar().subscribe({ next: d => { this.criterios.set(d); this.cargando.set(false); }, error: () => { this.error.set('No se pudieron cargar los criterios.'); this.cargando.set(false); } });
  }
  protected abrirNuevo(): void { this.form = this.vacio(); this.editandoId.set(null); this.modalAbierto.set(true); }
  protected abrirEditar(c: CriterioEvaluacion): void {
    this.form = {
      codigo: c.codigo ?? '', nombre: c.nombre ?? '', nombreCriterio: c.nombreCriterio ?? '',
      descripcion: c.descripcion ?? '', modalidadId: c.modalidadId, evaluadorRol: c.evaluadorRol ?? 'DOCENTE',
      puntajeMaximo: c.puntajeMaximo ?? 0, pesoPorcentual: c.pesoPorcentual ?? 0, estado: c.estado ?? 'ACTIVO'
    };
    this.editandoId.set(c.id); this.modalAbierto.set(true);
  }
  protected cerrar(): void { this.modalAbierto.set(false); }
  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.nombreCriterio?.trim()) { this.error.set('El nombre del criterio es obligatorio.'); return; }
    const editando = this.editandoId();
    this.guardando.set(true);
    const obs = editando == null ? this.service.crear(this.form) : this.service.actualizar(editando, this.form);
    obs.subscribe({ next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); }, error: e => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar el criterio.'); } });
  }
  protected async eliminar(c: CriterioEvaluacion): Promise<void> {
    const ok = await this.confirmacion.confirmar('criterio', c.nombreCriterio ?? '');
    if (!ok) return;
    this.service.eliminar(c.id).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar el criterio.') });
  }
  private vacio(): CriterioEvaluacionRequest {
    return { codigo: '', nombre: '', nombreCriterio: '', descripcion: '', modalidadId: null, evaluadorRol: 'DOCENTE', puntajeMaximo: 0, pesoPorcentual: 0, estado: 'ACTIVO' };
  }
}