import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-estudiante-evaluaciones',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './evaluaciones.html',
  styleUrl: './evaluaciones.css',
})
export class EstudianteEvaluaciones {
  private readonly http = inject(HttpClient);
  protected readonly evaluaciones = signal<any[]>([]);
  protected readonly practica = signal<any>(null);
  protected readonly documentos = signal<any[]>([]);
  protected readonly cargando = signal(true);

  constructor() {
    this.http.get<any>(`${environment.apiBaseUrl}/api/v1/practicas/mi-actual`).subscribe({ next: p => this.practica.set(p), error: () => this.practica.set(null) });
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/estudiante/evaluaciones`).subscribe({ next: r => { this.evaluaciones.set(r); this.cargando.set(false); }, error: () => this.cargando.set(false) });
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/estudiante/documentos`).subscribe({ next: r => this.documentos.set(r), error: () => {} });
  }

  constanciaHabilitada(): boolean {
    const p = this.practica();
    if (!p || !p.horasRequeridas) return false;
    if ((p.horasAcumuladas || 0) < p.horasRequeridas) return false;
    const docs = this.documentos();
    return docs.filter(d => d.esObligatorio).every(d => d.estado === 'APROBADO');
  }

  imprimir(): void { window.print(); }
}