import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ExpedienteService } from './expediente-service';
import { Expediente, ExpedienteDetalle } from './expediente.model';

@Component({
  selector: 'app-expediente',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './expediente.html',
  styleUrl: './expediente.css',
})
export class ExpedienteComponent {
  private readonly service = inject(ExpedienteService);
  readonly registros = signal<Expediente[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');
  modalAbierto = signal(false);
  guardando = signal(false);

  practicaId: number | null = null;
  codigoExpediente = '';
  detalles: ExpedienteDetalle[] = [];

  nuevoDetalle: ExpedienteDetalle = { tipoDocumentoId: 0, pesoPorcentual: 0, estadoItem: 'PENDIENTE', archivoUrl: '', observacionDocente: '' };

  constructor() { this.cargar(); }
  cargar(): void {
    this.cargando.set(true);
    this.service.listar().subscribe({ next: r => { this.registros.set(r); this.cargando.set(false); }, error: () => { this.cargando.set(false); this.error.set('No se pudo cargar expedientes.'); } });
  }
  abrirNuevo(): void {
    this.practicaId = null; this.codigoExpediente = ''; this.detalles = []; this.modalAbierto.set(true); this.error.set(''); this.mensaje.set('');
  }
  cerrar(): void { this.modalAbierto.set(false); }
  agregarDetalle(): void {
    this.detalles = [...this.detalles, { ...this.nuevoDetalle }];
    this.nuevoDetalle = { tipoDocumentoId: 0, pesoPorcentual: 0, estadoItem: 'PENDIENTE', archivoUrl: '', observacionDocente: '' };
  }
  quitarDetalle(i: number): void { this.detalles = this.detalles.filter((_, idx) => idx !== i); }
  guardar(): void {
    if (this.guardando()) return;
    if (!this.practicaId || this.detalles.length === 0) { this.error.set('Práctica y al menos un detalle son obligatorios.'); return; }
    this.guardando.set(true);
    const req = { practicaId: this.practicaId, codigoExpediente: this.codigoExpediente || null, detalles: this.detalles } as any;
    this.service.crear(req).subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.mensaje.set('Expediente guardado.'); setTimeout(() => this.mensaje.set(''), 3000); this.cargar(); },
      error: (e) => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar.'); },
    });
  }
  activar(r: Expediente): void {
    if (!r.practicaId) return;
    this.service.activarPractica(r.id).subscribe({ next: () => { this.mensaje.set('Práctica activada.'); this.cargar(); }, error: e => this.error.set(e?.error?.message ?? 'No se pudo activar.') });
  }
}