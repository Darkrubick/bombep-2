import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EmpresaService } from './empresa-service';
import { Empresa, EmpresaRequest } from './empresa.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-empresa-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './empresa-list.html',
  styleUrl: './empresa-list.css',
})
export class EmpresaList {
  private readonly service = inject(EmpresaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly empresas = signal<Empresa[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly filtro = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);
  protected readonly editandoId = signal<number | null>(null);

  protected form: EmpresaRequest = this.vacio();

  protected readonly filtradas = computed(() => {
    const q = this.filtro().trim().toLowerCase();
    if (!q) return this.empresas();
    return this.empresas().filter(e =>
      e.codigo.toLowerCase().includes(q) ||
      e.nombre.toLowerCase().includes(q) ||
      (e.ruc ?? '').toLowerCase().includes(q) ||
      (e.rubro ?? '').toLowerCase().includes(q));
  });

  constructor() { this.cargar(); }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.service.listar().subscribe({
      next: d => { this.empresas.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar las empresas.'); this.cargando.set(false); },
    });
  }

  protected abrirNuevo(): void {
    this.form = this.vacio();
    this.editandoId.set(null);
    this.modalAbierto.set(true);
  }

  protected abrirEditar(e: Empresa): void {
    this.form = {
      codigo: e.codigo,
      nombre: e.nombre,
      ruc: e.ruc ?? '',
      email: e.email ?? '',
      telefono: e.telefono ?? '',
      direccion: e.direccion ?? '',
      rubro: e.rubro ?? '',
      estado: e.estado,
    };
    this.editandoId.set(e.id);
    this.modalAbierto.set(true);
  }

  protected cerrar(): void { this.modalAbierto.set(false); }

  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.nombre?.trim()) { this.error.set('El nombre es obligatorio.'); return; }
    if (!/^\d{11}$/.test((this.form.ruc ?? '').trim())) { this.error.set('El RUC debe tener exactamente 11 dígitos numéricos.'); return; }
    if (!this.form.rubro?.trim()) { this.error.set('El rubro es obligatorio.'); return; }
    const editando = this.editandoId();
    this.guardando.set(true);
    const obs = editando == null
      ? this.service.crear(this.form)
      : this.service.actualizar(editando, this.form);
    obs.subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.cargar(); },
      error: e => {
        this.guardando.set(false);
        this.error.set(e?.error?.message ?? 'No se pudo guardar la empresa.');
      },
    });
  }

  protected async eliminar(e: Empresa): Promise<void> {
    const ok = await this.confirmacion.confirmar('empresa', e.nombre);
    if (!ok) return;
    this.service.eliminar(e.id).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudo eliminar la empresa.'),
    });
  }

  protected generarVacantes(e: Empresa): void {
    const entrada = prompt(`¿Cuántas vacantes deseas generar para ${e.nombre}?`, '5');
    if (entrada === null) return;
    const cantidad = Number(entrada.trim());
    if (!Number.isInteger(cantidad) || cantidad <= 0) {
      this.error.set('La cantidad de vacantes debe ser un entero mayor a cero.');
      return;
    }
    this.service.generarVacantes(e.id, cantidad).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudieron generar las vacantes.'),
    });
  }

  private vacio(): EmpresaRequest {
    return { nombre: '', ruc: '', email: '', telefono: '', direccion: '', rubro: '', estado: 'ACTIVO' };
  }
}
