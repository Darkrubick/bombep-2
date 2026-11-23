import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ConvenioService } from './convenio-service';
import { Convenio, ConvenioRequest } from './convenio.model';
import { EmpresaService } from '../empresa/empresa-service';
import { Empresa } from '../empresa/empresa.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-convenio-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './convenio-list.html',
  styleUrl: './convenio-list.css',
})
export class ConvenioList {
  private readonly service = inject(ConvenioService);
  private readonly empresaService = inject(EmpresaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly convenios = signal<Convenio[]>([]);
  protected readonly empresas = signal<Empresa[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: ConvenioRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.convenios();
    return this.convenios().filter(c =>
      c.codigoConvenio.toLowerCase().includes(q) || (c.empresaNombre ?? '').toLowerCase().includes(q) ||
      c.tipoConvenio.toLowerCase().includes(q) || c.estado.toLowerCase().includes(q));
  });

  constructor() {
    this.cargar();
    this.empresaService.listar().subscribe({ next: e => this.empresas.set(e) });
  }

  protected cargar(): void {
    this.cargando.set(true); this.error.set('');
    this.service.listar().subscribe({ next: d => { this.convenios.set(d); this.cargando.set(false); }, error: () => { this.error.set('No se pudieron cargar los convenios.'); this.cargando.set(false); } });
  }
  protected abrirNuevo(): void { this.form = this.vacio(); this.editandoId.set(null); this.modalAbierto.set(true); }
  protected abrirEditar(c: Convenio): void {
    this.form = { codigoConvenio: c.codigoConvenio, empresaId: c.empresaId, tipoConvenio: c.tipoConvenio, fechaInicio: c.fechaInicio, fechaVencimiento: c.fechaVencimiento, archivoUrl: c.archivoUrl ?? '', estado: c.estado };
    this.editandoId.set(c.id); this.modalAbierto.set(true);
  }
  protected cerrar(): void { this.modalAbierto.set(false); }
  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.empresaId) { this.error.set('La empresa es obligatoria.'); return; }
    if (this.form.fechaVencimiento <= this.form.fechaInicio) { this.error.set('La fecha de vencimiento debe ser mayor.'); return; }
    const editando = this.editandoId();
    this.guardando.set(true);
    const obs = editando == null ? this.service.crear(this.form) : this.service.actualizar(editando, this.form);
    obs.subscribe({ next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); }, error: e => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar el convenio.'); } });
  }
  protected async eliminar(c: Convenio): Promise<void> {
    const ok = await this.confirmacion.confirmar('convenio', c.codigoConvenio);
    if (!ok) return;
    this.service.eliminar(c.id).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar el convenio.') });
  }
  private vacio(): ConvenioRequest {
    return { empresaId: null, tipoConvenio: 'MARCO', fechaInicio: '', fechaVencimiento: '', archivoUrl: '', estado: 'VIGENTE' };
  }
}