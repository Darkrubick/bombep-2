import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SupervisorEmpresaService } from './supervisor-service';
import { SupervisorEmpresa, SupervisorEmpresaRequest } from './supervisor.model';
import { EmpresaService } from '../empresa/empresa-service';
import { Empresa } from '../empresa/empresa.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-supervisor-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './supervisor-list.html',
  styleUrl: './supervisor-list.css',
})
export class SupervisorList {
  private readonly service = inject(SupervisorEmpresaService);
  private readonly empresaService = inject(EmpresaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly supervisores = signal<SupervisorEmpresa[]>([]);
  protected readonly empresas = signal<Empresa[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: SupervisorEmpresaRequest = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.supervisores();
    return this.supervisores().filter(s =>
      s.nombres.toLowerCase().includes(q) || (s.apellidos ?? '').toLowerCase().includes(q) ||
      s.correoCorporativo.toLowerCase().includes(q) || (s.empresaNombre ?? '').toLowerCase().includes(q));
  });

  constructor() {
    this.cargar();
    this.empresaService.listar().subscribe({ next: e => this.empresas.set(e) });
  }

  protected cargar(): void {
    this.cargando.set(true); this.error.set('');
    this.service.listar().subscribe({ next: d => { this.supervisores.set(d); this.cargando.set(false); }, error: () => { this.error.set('No se pudieron cargar los supervisores.'); this.cargando.set(false); } });
  }
  protected abrirNuevo(): void { this.form = this.vacio(); this.editandoId.set(null); this.modalAbierto.set(true); }
  protected abrirEditar(s: SupervisorEmpresa): void {
    this.form = { empresaId: s.empresaId, nombres: s.nombres, apellidos: s.apellidos ?? '', cargo: s.cargo ?? '', correoCorporativo: s.correoCorporativo, telefono: s.telefono ?? '', estado: s.estado, password: null };
    this.editandoId.set(s.id); this.modalAbierto.set(true);
  }
  protected cerrar(): void { this.modalAbierto.set(false); }
  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.nombres?.trim()) { this.error.set('Los nombres son obligatorios.'); return; }
    if (!this.form.correoCorporativo?.trim()) { this.error.set('El correo es obligatorio.'); return; }
    const editando = this.editandoId();
    const payload = { ...this.form, password: editando == null ? this.form.password : null };
    this.guardando.set(true);
    const obs = editando == null ? this.service.crear(payload) : this.service.actualizar(editando, payload);
    obs.subscribe({ next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); }, error: e => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar el supervisor.'); } });
  }
  protected async eliminar(s: SupervisorEmpresa): Promise<void> {
    const ok = await this.confirmacion.confirmar('supervisor', s.nombres);
    if (!ok) return;
    this.service.eliminar(s.id).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar el supervisor.') });
  }
  private vacio(): SupervisorEmpresaRequest {
    return { empresaId: null, nombres: '', apellidos: '', cargo: '', correoCorporativo: '', telefono: '', estado: 'ACTIVO', password: '' };
  }
}