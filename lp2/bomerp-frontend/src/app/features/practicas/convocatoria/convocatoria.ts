import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ConvocatoriaService } from './convocatoria-service';
import { Convocatoria } from './convocatoria.model';

@Component({
  selector: 'app-convocatoria',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './convocatoria.html',
  styleUrl: './convocatoria.css',
})
export class ConvocatoriaComponent {
  private readonly service = inject(ConvocatoriaService);
  readonly registros = signal<Convocatoria[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');
  modalAbierto = signal(false);
  guardando = signal(false);

  titulo = '';
  descripcion = '';
  empresaId: number | null = null;
  fechaInicio = '';
  fechaFin = '';

  constructor() { this.cargar(); }
  cargar(): void { this.cargando.set(true); this.service.listar().subscribe({ next: r => { this.registros.set(r); this.cargando.set(false); }, error: () => { this.cargando.set(false); this.error.set('No se pudo cargar convocatorias.'); } }); }
  abrirNuevo(): void { this.titulo = ''; this.descripcion = ''; this.modalAbierto.set(true); this.error.set(''); this.mensaje.set(''); }
  cerrar(): void { this.modalAbierto.set(false); }
  guardar(): void {
    if (this.guardando()) return;
    if (!this.titulo.trim()) { this.error.set('Título obligatorio.'); return; }
    this.guardando.set(true);
    const req = { titulo: this.titulo, descripcion: this.descripcion, empresaId: this.empresaId, fechaInicio: this.fechaInicio || null, fechaFin: this.fechaFin || null, estado: 'ABIERTA' };
    this.service.crear(req).subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.mensaje.set('Convocatoria creada.'); setTimeout(() => this.mensaje.set(''), 3000); this.cargar(); },
      error: (e) => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar.'); },
    });
  }
  postular(conv: Convocatoria, estudianteId: number): void {
    this.service.postular(conv.id, { estudianteId, observacion: '' }).subscribe({ next: () => { this.mensaje.set('Postulación registrada.'); this.cargar(); }, error: e => this.error.set(e?.error?.message ?? 'No se pudo postular.') });
  }
}