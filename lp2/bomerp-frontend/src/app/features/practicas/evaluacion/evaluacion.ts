import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { EvaluacionService } from './evaluacion-service';
import { Evaluacion, EvaluacionDetalle } from './evaluacion.model';

@Component({
  selector: 'app-evaluacion',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './evaluacion.html',
  styleUrl: './evaluacion.css',
})
export class EvaluacionComponent {
  private readonly service = inject(EvaluacionService);
  readonly registros = signal<Evaluacion[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');
  readonly mensaje = signal('');
  modalAbierto = signal(false);
  guardando = signal(false);

  practicaId: number | null = null;
  detalles: EvaluacionDetalle[] = [];
  nuevoDetalle: EvaluacionDetalle = { criterioId: 0, peso: 0, puntajeObtenido: 0, comentario: '' };

  constructor() { this.cargar(); }
  cargar(): void { this.cargando.set(true); this.service.listar().subscribe({ next: r => { this.registros.set(r); this.cargando.set(false); }, error: () => { this.cargando.set(false); this.error.set('No se pudo cargar evaluaciones.'); } }); }
  abrirNuevo(): void { this.practicaId = null; this.detalles = []; this.modalAbierto.set(true); this.error.set(''); this.mensaje.set(''); }
  cerrar(): void { this.modalAbierto.set(false); }
  agregarDetalle(): void { this.detalles = [...this.detalles, { ...this.nuevoDetalle }]; this.nuevoDetalle = { criterioId: 0, peso: 0, puntajeObtenido: 0, comentario: '' }; }
  quitarDetalle(i: number): void { this.detalles = this.detalles.filter((_, idx) => idx !== i); }
  guardar(): void {
    if (this.guardando()) return;
    if (!this.practicaId || this.detalles.length === 0) { this.error.set('Práctica y criterios obligatorios.'); return; }
    this.guardando.set(true);
    const req = { practicaId: this.practicaId, detalles: this.detalles } as any;
    this.service.crear(req).subscribe({
      next: () => { this.guardando.set(false); this.modalAbierto.set(false); this.mensaje.set('Evaluación guardada.'); setTimeout(() => this.mensaje.set(''), 3000); this.cargar(); },
      error: (e) => { this.guardando.set(false); this.error.set(e?.error?.message ?? 'No se pudo guardar.'); },
    });
  }
  cerrarEval(r: Evaluacion): void { this.service.cerrar(r.id).subscribe({ next: () => { this.mensaje.set('Evaluación cerrada.'); this.cargar(); }, error: e => this.error.set(e?.error?.message ?? 'No se pudo cerrar.') }); }
}