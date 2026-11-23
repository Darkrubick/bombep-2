import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { DatePipe, CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';
import { keycloak } from '../../../core/auth/keycloak';

interface EstudianteSel { id: number; codigo: string; nombre: string; }
interface Datos { codigo: string; estudiante: string; fecha: string; estado: string; observaciones: string; }
interface Registro extends Datos { id: number; }

@Component({ selector: 'app-seguimiento', imports: [FormsModule, DatePipe, CommonModule], templateUrl: './seguimiento.html', styleUrl: './seguimiento.css' })
export class Seguimiento {
  private readonly http = inject(HttpClient);
  private readonly confirmacion = inject(ConfirmarEliminacionService);
  private readonly api = `${environment.apiBaseUrl}/api/v1/seguimientos`;
  readonly esAdmin = keycloak.hasRealmRole('ADMIN');
  readonly registros = signal<Registro[]>([]);
  readonly estudiantes = signal<EstudianteSel[]>([]);
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly guardando = signal(false);
  id: number | null = null;
  datos: Datos = this.vacio();
  constructor() { this.cargar(); this.cargarEstudiantes(); }
  cargarEstudiantes(): void { this.http.get<EstudianteSel[]>(`${environment.apiBaseUrl}/api/v1/estudiantes`).subscribe({ next: r => this.estudiantes.set(r), error: () => {} }); }
  seleccionarEstudiante(id: string): void {
    const e = this.estudiantes().find(x => String(x.id) === id);
    if (e) { this.datos.codigo = e.codigo; this.datos.estudiante = e.nombre; }
  }
  private vacio(): Datos { return { codigo: '', estudiante: '', fecha: '', estado: 'PENDIENTE', observaciones: '' }; }
  cargar(): void { this.http.get<Registro[]>(this.api).subscribe({ next: r => this.registros.set(r), error: () => this.error.set('No se pudo cargar el seguimiento.') }); }
  editar(r: Registro): void { this.id = r.id; this.datos = { codigo: r.codigo, estudiante: r.estudiante, fecha: r.fecha, estado: r.estado, observaciones: r.observaciones ?? '' }; this.error.set(''); this.mensaje.set(''); }
  cancelar(): void { this.id = null; this.datos = this.vacio(); }
  guardar(): void {
    if (this.guardando()) return;
    if (!this.datos.codigo.trim() || !this.datos.estudiante.trim() || !this.datos.fecha) { this.error.set('Completa el código, nombre y fecha.'); return; }
    this.guardando.set(true); this.error.set(''); this.mensaje.set('');
    const peticion = this.id === null ? this.http.post(this.api, this.datos) : this.http.put(`${this.api}/${this.id}`, this.datos);
    peticion.subscribe({ next: () => { this.guardando.set(false); this.cancelar(); this.mensaje.set('Seguimiento guardado.'); this.cargar(); }, error: () => { this.guardando.set(false); this.error.set('No se pudo guardar. Verifica tus permisos y los datos.'); } });
  }
  async eliminar(r: Registro): Promise<void> {
    if (!(await this.confirmacion.confirmar('el seguimiento', r.estudiante))) return;
    this.http.delete(`${this.api}/${r.id}`).subscribe({ next: () => { if (this.id === r.id) this.cancelar(); this.cargar(); }, error: () => this.error.set('No se pudo eliminar el seguimiento. Verifica tus permisos.') });
  }
}
