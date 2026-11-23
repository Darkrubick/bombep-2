import { environment } from '../../../environments/environment';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

interface Registro {
  id: number;
  codigo: string;
  estudiante: string;
  estado: string;
  fecha: string;
  estadoAprobacion: string;
  revisadoPor?: string;
  fechaRevision?: string;
}

@Component({
  selector: 'app-aprobacion',
  imports: [CommonModule],
  template: `
    <section class="aprobacion">
      <header class="titulo">
        <h2>Aprobar asistencias</h2>
        <p>Revisa las asistencias pendientes de tus estudiantes.</p>
      </header>

      @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
      @if (mensaje()) { <p class="ok">{{ mensaje() }}</p> }

      @if (pendientes().length === 0) {
        <p class="vacio">No hay asistencias pendientes.</p>
      } @else {
        <div class="tabla-scroll">
          <table class="tabla">
            <thead>
              <tr>
                <th>Código</th>
                <th>Estudiante</th>
                <th>Estado</th>
                <th>Fecha</th>
                <th>Foto</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              @for (r of pendientes(); track r.id) {
                <tr>
                  <td>{{ r.codigo }}</td>
                  <td>{{ r.estudiante }}</td>
                  <td>{{ r.estado }}</td>
                  <td>{{ r.fecha | date:'short' }}</td>
                  <td><button type="button" class="link" (click)="verFoto(r.id)">Ver</button></td>
                  <td class="acciones">
                    <button type="button" class="aprobar" (click)="decidir(r.id, 'aprobar')">Aprobar</button>
                    <button type="button" class="rechazar" (click)="decidir(r.id, 'rechazar')">Rechazar</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (fotoModal()) {
        <div class="modal" (click)="cerrarFoto()">
          <img [src]="fotoModal()" alt="Foto de asistencia">
        </div>
      }
    </section>
  `,
  styles: [`
    .aprobacion { padding: 1.5rem; max-width: 1300px; margin: 0 auto; }
    .titulo { margin-bottom: 1.25rem; }
    .titulo h2 { margin: 0; color: #1a2b5f; }
    .titulo p { color: #666; margin: .25rem 0 0; font-size: .9rem; }
    .error { background: #fde8ec; color: #8a1030; padding: .75rem 1rem; border-radius: 6px; margin-bottom: 1rem; }
    .ok { background: #d6f5e0; color: #0a7f3f; padding: .75rem 1rem; border-radius: 6px; margin-bottom: 1rem; }
    .vacio { color: #777; font-style: italic; padding: 2rem; text-align: center; background: #f7f8fc; border-radius: 8px; }
    .tabla-scroll { overflow-x: auto; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,.05); }
    .tabla { width: 100%; border-collapse: collapse; background: white; }
    .tabla th, .tabla td { padding: .65rem 1rem; text-align: left; border-bottom: 1px solid #eef; font-size: .9rem; white-space: nowrap; }
    .tabla th { background: #f0f3fb; color: #1a2b5f; font-weight: 600; font-size: .8rem; text-transform: uppercase; letter-spacing: .3px; }
    .tabla tbody tr:hover { background: #fafbff; }
    .acciones { white-space: nowrap; }
    .link { background: none; border: 0; color: #1a2b5f; cursor: pointer; font: inherit; font-weight: 500; }
    .link:hover { text-decoration: underline; }
    .aprobar { background: #0a7f3f; color: white; border: 0; padding: .4rem .8rem; border-radius: 6px; margin-right: .5rem; cursor: pointer; font: inherit; font-size: .85rem; }
    .aprobar:hover { background: #086a34; }
    .rechazar { background: #b00020; color: white; border: 0; padding: .4rem .8rem; border-radius: 6px; cursor: pointer; font: inherit; font-size: .85rem; }
    .rechazar:hover { background: #92001a; }
    .modal { position: fixed; inset: 0; background: rgba(0,0,0,.75); display: grid; place-items: center; z-index: 50; }
    .modal img { max-width: 90vw; max-height: 90vh; }
    @media (max-width: 640px) {
      .aprobacion { padding: 1rem; }
    }
  `],
})
export class Aprobacion {
  private readonly http = inject(HttpClient);
  private readonly api = location.protocol === 'https:' ? '/api/v1/asistencias' : `${environment.apiBaseUrl}/api/v1/asistencias`;
  readonly pendientes = signal<Registro[]>([]);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly fotoModal = signal('');

  constructor() { this.cargar(); }

  cargar(): void {
    this.http.get<Registro[]>(`${this.api}/pendientes`).subscribe({
      next: r => this.pendientes.set(r),
      error: () => this.error.set('No se pudieron cargar las asistencias pendientes.'),
    });
  }

  decidir(id: number, accion: 'aprobar' | 'rechazar'): void {
    this.error.set(''); this.mensaje.set('');
    this.http.post(`${this.api}/${id}/${accion}`, {}).subscribe({
      next: () => {
        this.mensaje.set(accion === 'aprobar' ? 'Asistencia aprobada.' : 'Asistencia rechazada.');
        this.cargar();
      },
      error: () => this.error.set('No se pudo completar la acción.'),
    });
  }

  verFoto(id: number): void {
    this.http.get(`${this.api}/${id}/foto`, { responseType: 'blob' }).subscribe({
      next: foto => {
        if (this.fotoModal()) URL.revokeObjectURL(this.fotoModal());
        this.fotoModal.set(URL.createObjectURL(foto));
      },
      error: () => this.error.set('No se pudo cargar la foto.'),
    });
  }

  cerrarFoto(): void {
    if (this.fotoModal()) { URL.revokeObjectURL(this.fotoModal()); this.fotoModal.set(''); }
  }
}
