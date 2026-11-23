import { environment } from '../../../../environments/environment';
import { Component, inject, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../../core/auth/auth.service';
import { keycloak } from '../../../core/auth/keycloak';

@Component({
  selector: 'app-estudiante-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule],
  templateUrl: './estudiante-layout.html',
  styleUrl: './estudiante-layout.css',
})
export class EstudianteLayout {
  private readonly auth = inject(AuthService);
  private readonly http = inject(HttpClient);
  readonly nombre = keycloak.tokenParsed?.['name'] || keycloak.tokenParsed?.['preferred_username'] || 'Estudiante';
  readonly codigo = keycloak.tokenParsed?.['preferred_username'] || '';
  readonly inicial = this.nombre.charAt(0).toUpperCase();
  readonly errorSesion = signal('');
  readonly cerrandoSesion = signal(false);

  constructor() {
    this.http.post(`${environment.apiBaseUrl}/api/v1/estudiantes/sync`, {}).subscribe({ error: () => {} });
  }

  async cerrarSesion(): Promise<void> {
    if (this.cerrandoSesion()) return;
    this.cerrandoSesion.set(true);
    try { await this.auth.cerrarSesion(); }
    catch { this.errorSesion.set('No se pudo cerrar sesión.'); this.cerrandoSesion.set(false); }
  }
}
