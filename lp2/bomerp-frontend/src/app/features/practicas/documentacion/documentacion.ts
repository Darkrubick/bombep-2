import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { keycloak } from '../../../core/auth/keycloak';

interface Registro {
  id: number;
  practicaId: number;
  tipoDocumentoId: number;
  tipoNombre: string;
  etapa: string;
  esObligatorio: boolean;
  archivoUrl: string;
  fechaSubida: string;
  estado: string;
  comentariosRevision: string;
}

@Component({
  selector: 'app-documentacion',
  imports: [CommonModule],
  templateUrl: './documentacion.html',
  styleUrl: './documentacion.css',
})
export class Documentacion {
  private readonly http = inject(HttpClient);
  private readonly esDocente = keycloak.hasRealmRole('DOCENTE') && !keycloak.hasRealmRole('ADMIN');
  private readonly api = this.esDocente
    ? `${environment.apiBaseUrl}/api/v1/docente/documentos`
    : `${environment.apiBaseUrl}/api/v1/admin/documentos`;
  readonly registros = signal<Registro[]>([]);
  readonly cargando = signal(true);
  readonly error = signal('');

  constructor() { this.cargar(); }

  cargar(): void {
    this.cargando.set(true);
    this.http.get<Registro[]>(this.api).subscribe({
      next: r => { this.registros.set(r); this.cargando.set(false); },
      error: () => { this.cargando.set(false); this.error.set('No se pudo cargar la documentación.'); },
    });
  }

  descargar(r: Registro): void {
    if (!r.archivoUrl) return;
    const url = `${environment.apiBaseUrl}/api/v1/archivos/${r.archivoUrl}`;
    window.open(url, '_blank');
  }
}
