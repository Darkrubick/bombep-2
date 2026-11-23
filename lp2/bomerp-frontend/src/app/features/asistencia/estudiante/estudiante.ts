import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { keycloak } from '../../../core/auth/keycloak';

@Component({
  selector: 'app-estudiante-asistencia',
  templateUrl: './estudiante.html',
  styleUrl: './estudiante.css',
})
export class Estudiante {
  private readonly http = inject(HttpClient);
  private readonly api = location.protocol === 'https:' ? '/api/v1/asistencias/mi' : `${environment.apiBaseUrl}/api/v1/asistencias/mi`;
  readonly nombre = keycloak.tokenParsed?.['name'] || '';
  readonly codigo = keycloak.tokenParsed?.['preferred_username'] || '';
  readonly error = signal('');
  readonly mensaje = signal('');
  readonly enviando = signal(false);
  foto: File | null = null;
  vista = '';

  seleccionar(event: Event): void {
    this.foto = (event.target as HTMLInputElement).files?.[0] ?? null;
    if (this.vista) URL.revokeObjectURL(this.vista);
    this.vista = this.foto ? URL.createObjectURL(this.foto) : '';
    this.error.set(''); this.mensaje.set('');
  }

  quitarFoto(selector?: HTMLInputElement): void {
    if (this.enviando()) return;
    this.limpiarFoto();
    if (selector) {
      selector.value = '';
      selector.focus();
    }
    this.error.set('');
    this.mensaje.set('');
  }

  private limpiarFoto(): void {
    if (this.vista) URL.revokeObjectURL(this.vista);
    this.foto = null;
    this.vista = '';
  }

  enviar(form: HTMLFormElement): void {
    if (this.enviando()) return;
    if (!this.foto || this.foto.size > 5_000_000 || this.foto.size === 0) {
      this.error.set('Selecciona una foto JPEG o PNG de hasta 5 MB.'); return;
    }
    const datos = new FormData();
    datos.append('foto', this.foto);
    this.enviando.set(true); this.error.set(''); this.mensaje.set('');
    this.http.post(this.api, datos).subscribe({
      next: () => {
        this.enviando.set(false); this.mensaje.set('Tu asistencia se registró correctamente.');
        this.limpiarFoto();
        form.reset();
      },
      error: (e) => {
        this.enviando.set(false);
        const msg = e?.error?.message || (typeof e?.error === 'string' ? e.error : null);
        this.error.set(msg || 'No se pudo registrar la asistencia. Comprueba la foto y que tengas una práctica activa.');
      },
    });
  }
}
