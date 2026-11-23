import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-docente-practicantes',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './practicantes.html',
  styleUrl: './practicantes.css',
})
export class DocentePracticantes {
  private readonly http = inject(HttpClient);
  protected readonly practicantes = signal<any[]>([]);
  protected readonly cargando = signal(true);

  constructor() {
    this.http.get<any[]>(`${environment.apiBaseUrl}/api/v1/docente/practicantes`).subscribe({
      next: r => { this.practicantes.set(r); this.cargando.set(false); },
      error: () => this.cargando.set(false),
    });
  }

  progreso(p: any): number {
    if (!p.horasRequeridas) return 0;
    return Math.min(100, Math.round((p.horasAcumuladas || 0) * 100 / p.horasRequeridas));
  }
}