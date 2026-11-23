import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-docente-justificaciones',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './justificaciones.html',
  styleUrl: './justificaciones.css',
})
export class DocenteJustificaciones {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1/docente/justificaciones`;
  protected readonly justificaciones = signal<any[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');

  constructor() { this.cargar(); }
  cargar(): void {
    this.cargando.set(true);
    this.http.get<any[]>(this.api).subscribe({ next: r => { this.justificaciones.set(r); this.cargando.set(false); }, error: () => this.cargando.set(false) });
  }
  revisar(id: number, estado: string): void {
    this.http.post(`${this.api}/${id}/revisar`, { estado, comentario: '' }).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo revisar.') });
  }
}