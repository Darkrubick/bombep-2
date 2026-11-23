import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-estudiante-mi-practica',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './mi-practica.html',
  styleUrl: './mi-practica.css',
})
export class EstudianteMiPractica {
  private readonly http = inject(HttpClient);
  protected readonly practica = signal<any>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');

  constructor() {
    this.http.get<any>(`${environment.apiBaseUrl}/api/v1/practicas/mi-actual`).subscribe({
      next: p => { this.practica.set(p); this.cargando.set(false); },
      error: () => { this.practica.set(null); this.cargando.set(false); },
    });
  }

  progreso(): number {
    const p = this.practica();
    if (!p || !p.horasRequeridas) return 0;
    return Math.min(100, Math.round((p.horasAcumuladas || 0) * 100 / p.horasRequeridas));
  }
}