import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-estudiante-documentacion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './documentacion.html',
  styleUrl: './documentacion.css',
})
export class EstudianteDocumentacion {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiBaseUrl}/api/v1/estudiante/documentos`;
  protected readonly documentos = signal<any[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected archivos: Record<number, File | null> = {};
  protected archivoLibre: File | null = null;

  constructor() { this.cargar(); }
  cargar(): void {
    this.cargando.set(true);
    this.http.get<any[]>(this.api).subscribe({ next: r => { this.documentos.set(r); this.cargando.set(false); }, error: () => { this.cargando.set(false); this.error.set('No se pudo cargar la documentación.'); } });
  }
  seleccionar(tipoId: number, event: Event): void { this.archivos[tipoId] = (event.target as HTMLInputElement).files?.[0] ?? null; }
  subir(tipoId: number): void {
    const file = this.archivos[tipoId];
    if (!file) { this.error.set('Selecciona un archivo.'); return; }
    const fd = new FormData();
    fd.append('tipoDocumentoId', String(tipoId));
    fd.append('archivo', file);
    this.http.post(this.api, fd).subscribe({ next: () => { this.archivos[tipoId] = null; this.cargar(); }, error: () => this.error.set('No se pudo subir el archivo.') });
  }
  eliminar(id: number): void { this.http.delete(`${this.api}/${id}`).subscribe({ next: () => this.cargar(), error: () => this.error.set('No se pudo eliminar.') }); }

  seleccionarLibre(event: Event): void { this.archivoLibre = (event.target as HTMLInputElement).files?.[0] ?? null; }
  subirLibre(): void {
    if (!this.archivoLibre) { this.error.set('Selecciona un archivo.'); return; }
    const fd = new FormData();
    fd.append('tipoDocumentoId', '0');
    fd.append('archivo', this.archivoLibre);
    this.http.post(this.api, fd).subscribe({ next: () => { this.archivoLibre = null; this.cargar(); }, error: () => this.error.set('No se pudo subir el archivo.') });
  }

  protected readonly vistaUrl = signal('');
  protected readonly vistaHtml = signal('');
  protected readonly esImagen = signal(false);
  protected readonly zoom = signal(1);

  verArchivo(url: string): void {
    if (!url) return;
    const full = `${environment.apiBaseUrl}/api/v1/archivos/${url}`;
    this.vistaUrl.set(full);
    this.vistaHtml.set('');
    this.esImagen.set(/\.(png|jpe?g|gif|webp)$/i.test(url));
    this.zoom.set(1);
  }
  cerrarVista(): void { this.vistaUrl.set(''); this.vistaHtml.set(''); this.esImagen.set(false); this.zoom.set(1); }
  zoomIn(): void { this.zoom.set(Math.min(2, this.zoom() + 0.1)); }
  zoomOut(): void { this.zoom.set(Math.max(0.5, this.zoom() - 0.1)); }
  zoomReset(): void { this.zoom.set(1); }
}